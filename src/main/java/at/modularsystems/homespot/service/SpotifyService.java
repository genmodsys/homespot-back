package at.modularsystems.homespot.service;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import at.modularsystems.homespot.HomespotApplication;
import at.modularsystems.homespot.dto.AlbumDto;
import at.modularsystems.homespot.dto.AlbumDtoBuilder;
import at.modularsystems.homespot.dto.CurrentlyPlayingDto;
import at.modularsystems.homespot.dto.QueueDto;
import at.modularsystems.homespot.dto.SpotifyAlbumResponse;
import at.modularsystems.homespot.dto.SpotifyAlbumResponse.Item;
import at.modularsystems.homespot.dto.SpotifyAlbumsResponse;
import at.modularsystems.homespot.dto.SpotifyDevicesResponse;
import at.modularsystems.homespot.dto.SpotifyQueue;
import at.modularsystems.homespot.dto.SpotifyQueue.QueueTrack;
import at.modularsystems.homespot.dto.SpotifyTrack;
import at.modularsystems.homespot.dto.SpotifyTrackResponse;
import at.modularsystems.homespot.dto.TrackDto;
import at.modularsystems.homespot.entity.Album;
import at.modularsystems.homespot.entity.DeviceSetting;
import at.modularsystems.homespot.entity.Track;
import at.modularsystems.homespot.mapper.AlbumSpotifyMapper;
import at.modularsystems.homespot.mapper.CurrentlyPlayingMapper;
import at.modularsystems.homespot.repository.AlbumRepository;
import at.modularsystems.homespot.repository.DeviceSettingRepository;
import at.modularsystems.homespot.security.SecurityConfig;
import tools.jackson.databind.JsonNode;

@Service
public class SpotifyService {

	private static final String PLAYER_URI = "https://api.spotify.com/v1/me/player/";
	private static final String SPOTIFY_PRINCIPAL = SecurityConfig.SPOTIFY_PRINCIPAL;
	public static final String REGISTRATION_ID = "spotify";

	private final static Logger logger = LogManager.getLogger(SpotifyService.class);

	@Autowired
	private AlbumRepository albumRepository;

	@Autowired
	private TrackService trackService;

	@Autowired
	private DeviceSettingRepository deviceRepository;

	@Autowired
	private OAuth2AuthorizedClientManager authorizedClientManager;

	private final RestTemplate restTemplate = new RestTemplate();

	private String deviceId = "";

	// Handle Spotify Error HTTP 429 ‘Too Many Requests’
	private volatile long retryAfterUntil = 0;

	public SpotifyService(OAuth2AuthorizedClientService clientService, ClientRegistrationRepository clients) {

		OAuth2AuthorizedClientProvider provider = OAuth2AuthorizedClientProviderBuilder.builder().authorizationCode()
				.refreshToken() // enable automatic refresh
				.build();
		AuthorizedClientServiceOAuth2AuthorizedClientManager manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(
				clients, clientService);
		manager.setAuthorizedClientProvider(provider);

		this.authorizedClientManager = manager;
	}

	/** Fixed principal for all */
	private Authentication getServerAuthentication() {
		return new UsernamePasswordAuthenticationToken(SPOTIFY_PRINCIPAL, null, Collections.emptyList());
	}

	private String getAccessToken() {
		OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest.withClientRegistrationId(REGISTRATION_ID)
				.principal(getServerAuthentication()).build();

		OAuth2AuthorizedClient client = authorizedClientManager.authorize(request);
		if (client == null) {
			throw new IllegalStateException("Not authorized. /oauth2/authorization/spotify");
		}
		OAuth2AccessToken accessToken = client.getAccessToken();

		return accessToken.getTokenValue();
	}

	private HttpHeaders getHeaders() {
		checkRateLimit();

		String token = getAccessToken();
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(token);
		return headers;
	}

	private void checkRateLimit() {
		if (System.currentTimeMillis() < retryAfterUntil) {
			logger.fatal("checkRatelimit failed retryAfter: " + retryAfterUntil);
//			throw new IllegalStateException("Spotify rate limit active");
			// now that's rude.
			System.exit(0);
		}
	}

	private void handle429(HttpClientErrorException e) {
		if (e.getStatusCode().value() == 429) {
			logger.debug("status 429");
			String retryAfter = e.getResponseHeaders().getFirst("Retry-After");

			long seconds = retryAfter != null ? Long.parseLong(retryAfter) : 10;

			retryAfterUntil = System.currentTimeMillis() + seconds * 1000L;

			logger.warn("Spotify rate limit: retry after {} seconds", seconds);
		}
	}

	public CurrentlyPlayingDto getCurrentlyPlaying(OAuth2AuthenticationToken authentication) {
		checkRateLimit();

		try {
			CurrentlyPlayingDto currentlyPlaying = currentlyPlaying(authentication);
			return currentlyPlaying;

		} catch (HttpClientErrorException.TooManyRequests e) {
			logger.error("Spotify 429: {}", e.getResponseBodyAsString());
			handle429(e);
			logger.error("Retry-After: {}", e.getResponseHeaders().getFirst("Retry-After"));
			throw e;

		} catch (HttpClientErrorException e) {
			logger.debug("currentlyPlaying request failed: " + e);
			handle429(e);
			throw e;
		}
	}

	private CurrentlyPlayingDto currentlyPlaying(OAuth2AuthenticationToken authentication) {
		HttpHeaders headers = getHeaders();
		HttpEntity<Void> entity = new HttpEntity<>(headers);

		String url = "https://api.spotify.com/v1/me/player/currently-playing";
		ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);

		JsonNode root = response.getBody();
		CurrentlyPlayingDto dto = CurrentlyPlayingMapper.toDto(root);

		return dto;
	}

	private String spotifyId(String uri) {
		return uri.substring(uri.lastIndexOf(':') + 1);
	}

	public AlbumDto getAlbumStub(String albumUri) {
		logger.debug("getAlbumStub: " + albumUri);

		String albumId = spotifyId(albumUri);
		String token = getAccessToken();

		HttpHeaders headers = getHeaders();

		HttpEntity<Void> entity = new HttpEntity<>(headers);

		String url = "https://api.spotify.com/v1/albums/" + albumId;
		ResponseEntity<SpotifyAlbumResponse> response = restTemplate.exchange(url, HttpMethod.GET, entity,
				SpotifyAlbumResponse.class);

		@Nullable
		SpotifyAlbumResponse body = response.getBody();
		String artist = body.artists.get(0).name;
		List<Item> items = body.tracks.items;

		List<TrackDto> dtoTracks = items.stream().map(TrackDto::spotifyToDto).toList();
		String addedAt = Instant.now().toString();

		AlbumDto dtoAlbum = AlbumDtoBuilder.builder().uri(body.uri).artist(artist).album(body.name).addedAt(addedAt)
				.cover(body.images.get(0).url).tracks(dtoTracks).copyright(body.copyrights.get(0).text)
				.copyrightType(body.copyrights.get(0).type).releaseDate(body.releaseDate).inlibrary(false).build();

		return dtoAlbum;
	}

	public int refreshAlbums() {

		logger.debug("refresh with maxImport: {} and importTracks: {}", HomespotApplication.maxImport,
				HomespotApplication.importTracks);
		HttpHeaders headers = getHeaders();

		HttpEntity<Void> entity = new HttpEntity<>(headers);

		int offset = 0;
		int limit = 50;
		int total = Integer.MAX_VALUE;
		int albumCounter = 0;

		while (offset < total) {
			logger.debug("get Response");
			String url = "https://api.spotify.com/v1/me/albums?limit=" + limit + "&offset=" + offset;
			ResponseEntity<SpotifyAlbumsResponse> response = restTemplate.exchange(url, HttpMethod.GET, entity,
					SpotifyAlbumsResponse.class);

			SpotifyAlbumsResponse body = response.getBody();
			total = body.getTotal();

			for (SpotifyAlbumsResponse.Item item : body.getItems()) {
				String uri = item.getAlbum().getUri();
				if (!albumRepository.existsByUri(uri)) {
					albumCounter += saveNewAlbum(item);
					logger.debug("new albumCounter: " + albumCounter);
				}
				if (albumCounter >= HomespotApplication.maxImport) {
					logger.info("maxImport reached. exit refresh");
					return albumCounter;
				}
			}

			offset += limit;

		}
		return albumCounter;
	}

	private int saveNewAlbum(SpotifyAlbumsResponse.Item spotifyItem) {

		SpotifyAlbumsResponse.Album spotifyAlbum = spotifyItem.getAlbum();

		Album entity = AlbumSpotifyMapper.toEntity(spotifyAlbum);
		entity.setAddedAt(spotifyItem.getAdded_at());
		logger.debug("saving album: " + entity);

		/*
		 * Fetch tracks here on your own risk, it can be done in addTracksToAlbum
		 * method. Using while refreshAlbums() may result in too many requests and
		 * block account.
		 */

		if (HomespotApplication.importTracks) {
			List<Track> tracks = getAlbumTracks(entity.getUri());

			for (Track track : tracks) {
				track.setAlbum(entity);
			}

			entity.setTracks(tracks);

		}

		albumRepository.save(entity);
//		return tracks.size();
		return 1;
	}

	public List<Track> getAlbumTracks(String albumId) {

		logger.debug("geAlbumTracks()");
		String token = getAccessToken();

		HttpHeaders headers = getHeaders();

		HttpEntity<Void> entity = new HttpEntity<>(headers);
		String replace = albumId.replace("spotify:album:", "");

		String url = "https://api.spotify.com/v1/albums/" + replace + "/tracks";
		ResponseEntity<SpotifyTrackResponse> response = restTemplate.exchange(url, HttpMethod.GET, entity,
				SpotifyTrackResponse.class);

		return response.getBody().items().stream().map(this::convertTrack).toList();
	}

	private Track convertTrack(SpotifyTrack spotifyTrack) {
		Track t = new Track();
		t.setDiscNumber(spotifyTrack.discNumber);
		t.setDurationMs(spotifyTrack.durationMs);
		t.setName(spotifyTrack.name);
		t.setSpotifyId(spotifyTrack.uri);
		t.setTrackNumber(spotifyTrack.trackNumber);
		t.setUri(spotifyTrack.uri);
		return t;
	}

	public void pause() {
		callAction("pause", HttpMethod.PUT);
	}

	public void next() {
		callAction("next", HttpMethod.POST);
	}

	public void previous() {
		callAction("previous", HttpMethod.POST);

	}

	public HttpStatusCode seek(Integer positionMs) {
		HttpHeaders headers = getHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		String uri = PLAYER_URI + "seek";
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(uri).queryParam("position_ms", positionMs);

		HttpEntity<Object> entity = new HttpEntity<>(headers);
		HttpStatusCode ret = null;
		try {
			ResponseEntity<String> responseEntity = restTemplate.exchange(uriBuilder.toUriString(), HttpMethod.PUT,
					entity, String.class);
			ret = responseEntity.getStatusCode();
		} catch (HttpClientErrorException e) {
			logger.error("Spotify error: " + e);
			throw e;
		}
		return ret;
	}

	public void callAction(String action, HttpMethod method) {
		tracePlayerState();

		HttpHeaders headers = activateDevice();
		headers.setContentType(MediaType.APPLICATION_JSON);

		String uri = PLAYER_URI + action;
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(uri).queryParam("device_id", deviceId);

		HttpEntity<Object> entity = new HttpEntity<>(headers);

		try {
			ResponseEntity<String> responseEntity = restTemplate.exchange(uriBuilder.toUriString(), method, entity,
					String.class);
		} catch (HttpClientErrorException e) {
			logger.error("Spotify error: " + e);
			throw e;
		}

	}

	public void playAlbumTrack(String trackUri) {
		List<Track> track = trackService.getTrackWithFollowing(trackUri);

		// track is not stored. activated from album-stub on album.component
		if (track.isEmpty()) {
			playTrack(trackUri);
		} else {
			List<String> collect = track.stream().map(t -> t.getUri()).collect(Collectors.toList());
			playTracks(collect);
		}

	}

	private void playTracks(List<String> trackUris) {

		HttpHeaders headers = activateDevice();

		Map<String, Object> body = Map.of("uris", trackUris);
		HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

		restTemplate.exchange(PLAYER_URI + "play", HttpMethod.PUT, entity, Void.class);
	}

	public void playTrack(String trackUri) {
		playTracks(List.of(trackUri));
	}

	public List<SpotifyDevicesResponse.Item> getDevices() {
		HttpHeaders headers = getHeaders();

		HttpEntity<Void> entity = new HttpEntity<>(headers);
		String url = "https://api.spotify.com/v1/me/player/devices";
		ResponseEntity<SpotifyDevicesResponse> response = restTemplate.exchange(url, HttpMethod.GET, entity,
				SpotifyDevicesResponse.class);

		SpotifyDevicesResponse body = response.getBody();
		List<SpotifyDevicesResponse.Item> devices = response.getBody().devices;

		return devices;

	}

	public HttpHeaders activateDevice() {
		HttpHeaders headers = getHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		Map<String, Object> deviceBody = new HashMap<>();

		deviceBody.put("play", false);

		DeviceSetting device = deviceRepository.findById(1L).orElse(null);
		if (device == null || device.getDeviceId().isEmpty()) {
			logger.debug("no stored device. find any");
			List<SpotifyDevicesResponse.Item> devices = getDevices();
			if (devices.isEmpty()) {
				logger.fatal("not any device found");
			} else {
				deviceId = getDevices().getFirst().id;
				logger.debug("found device: " + deviceId);
			}

		} else {
			deviceId = device.getDeviceId();
		}

		deviceBody.put("device_ids", List.of(deviceId));
		HttpEntity<Map<String, Object>> deviceEntity = new HttpEntity<>(deviceBody, headers);
		restTemplate.exchange(PLAYER_URI, HttpMethod.PUT, deviceEntity, String.class);

		return headers;
	}

	public void play(String albumUri) {
		logger.debug("play uri: " + albumUri);

		HttpHeaders headers = activateDevice();

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(PLAYER_URI + "play")
				.queryParam("device_id", deviceId);

		Map<String, Object> body = new HashMap<>();

		if (albumUri != null && !albumUri.isEmpty()) {
			body.put("context_uri", albumUri);
		}

		HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

		logger.debug("Starting playback on device '{}'", deviceId);
		ResponseEntity<String> responseEntity = restTemplate.exchange(uriBuilder.toUriString(), HttpMethod.PUT, entity,
				String.class);

		logger.debug("Play response: '{}'", responseEntity.getStatusCode());

	}

	public void tracePlayerState() {
		if (logger.isTraceEnabled()) {
			
			logger.trace("tracePlayerState");
			HttpHeaders headers = getHeaders();
			HttpEntity<Void> entity = new HttpEntity<>(headers);

			ResponseEntity<String> response = restTemplate.exchange(PLAYER_URI, HttpMethod.GET, entity, String.class);
			logger.trace(response);

		}
	}

	public QueueDto getQueue() {

		HttpHeaders headers = getHeaders();

		HttpEntity<Void> request = new HttpEntity<>(headers);
		String url = "https://api.spotify.com/v1/me/player/queue";
		RestTemplate restTemplate = new RestTemplate();
		ResponseEntity<SpotifyQueue> response = restTemplate.exchange(url, HttpMethod.GET, request, SpotifyQueue.class);

		@Nullable
		SpotifyQueue body = response.getBody();
		QueueDto queueDto = new QueueDto();
		List<QueueTrack> queue = body.getQueue();

		LinkedHashSet<String> set = new LinkedHashSet<String>();
		int trackNum = 1;
		for (QueueTrack spotifyTrack : queue) {
			String uri = spotifyTrack.getUri();
			if (set.contains(uri)) {
				logger.debug("found duplicate; " + spotifyTrack.getName());
			} else {
				spotifyTrack.setDiscNumber(1);
				spotifyTrack.setTrackNumber(trackNum++);

				TrackDto dto = spotifyTrack.toDto();
				queueDto.addTrack(dto);
				set.add(uri);
			}

		}
		logger.debug("getQueue() size: " + queueDto.queue.size());
		return queueDto;
	}

	public AlbumDto addTracksToAlbum(String albumUri) {
		logger.debug("addTracksToAlbum: {}", albumUri);

		Album albumEntity = albumRepository.findByUri(albumUri)
				.orElseThrow(() -> new IllegalArgumentException("album not found in database: " + albumUri));

		logger.debug("album exists but has no tracks. fetching from Spotify: {}", albumUri);

		AlbumDto albumDto = getAlbumStub(albumUri);

		List<Track> tracks = albumDto.tracks().stream().map(TrackDto::toEntity)
				.peek(track -> track.setAlbum(albumEntity)).toList();

		tracks.stream().forEach(albumEntity::addTrack);

		logger.debug("saving album with tracks: {} track count: {}", albumEntity.getAlbum(), tracks.size());

		albumRepository.save(albumEntity);

		return AlbumDto.entityToDto(albumEntity);
	}

	public AlbumDto addAlbum(String uri) {
		logger.debug("addAlbum: " + uri);
		AlbumDto albumStub = getAlbumStub(uri);

		Album album = albumStub.toEntity();
		List<Track> tracks = albumStub.tracks().stream().map(TrackDto::toEntity).toList();
		tracks.stream().forEach(t -> t.setAlbum(album));
		album.setTracks(tracks);

		albumRepository.save(album);

		return albumStub;
	}

}
