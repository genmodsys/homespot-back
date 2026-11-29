package at.modularsystems.homespot.controller;

import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.dto.AlbumDto;
import at.modularsystems.homespot.dto.CurrentlyPlayingDto;
import at.modularsystems.homespot.dto.QueueDto;
import at.modularsystems.homespot.dto.SpotifyDevicesResponse.Item;
import at.modularsystems.homespot.service.SpotifyService;

@RestController
@RequestMapping("/sp")
public class SpotifyController {

	private final static Logger logger = LogManager.getLogger(SpotifyController.class);

	@Autowired
	private final SpotifyService spotifyService;

	public SpotifyController(SpotifyService spotifyService) {
		this.spotifyService = spotifyService;
	}

	@GetMapping("/queue")
	public QueueDto getQueue() {
		QueueDto queue = spotifyService.getQueue();
		return queue;
	}

	@GetMapping("/devices")
	public List<Item> getDevices(OAuth2AuthenticationToken authentication) {
		List<Item> devices = spotifyService.getDevices();
		return devices;
	}

	@GetMapping("/status")
	public CurrentlyPlayingDto status(OAuth2AuthenticationToken authentication) {
		CurrentlyPlayingDto currentlyPlaying = spotifyService.getCurrentlyPlaying(authentication);
		return currentlyPlaying;
	}

	@PostMapping("/addalbum/{uri}")
	public AlbumDto addAlbum(@PathVariable String uri) {

		AlbumDto albumDto = spotifyService.addAlbum(uri);

		return albumDto;
	}

	@PostMapping("/import")
	public ResponseEntity<Void> importAlbums() {
		int albumsRefreshed = spotifyService.refreshAlbums();
	    return ResponseEntity.ok().build();
	}

	@GetMapping("/refresh")
	public ResponseEntity<Map<String, String>> refresh(OAuth2AuthenticationToken authentication) {
		logger.debug("refresh()");
		int albumsRefreshed = spotifyService.refreshAlbums();
		return ResponseEntity.ok(Map.of("status", "ok"));

	}

	@PutMapping("/seek")
	public ResponseEntity<Map<String, String>> seek(@RequestParam Integer positionMs) {
		logger.debug("seek(): " + positionMs);
		HttpStatusCode seek = spotifyService.seek(positionMs);
		if (seek.is2xxSuccessful()) {
			return ResponseEntity.ok(Map.of("status", "ok"));
		} else {
			return ResponseEntity.status(seek).body(Map.of("status", "error"));
		}
	}

	@GetMapping("/previous")
	public ResponseEntity<Map<String, String>> previous(OAuth2AuthenticationToken authentication) {
		spotifyService.previous();
		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	@GetMapping("/next")
	public ResponseEntity<Map<String, String>> next(OAuth2AuthenticationToken authentication) {
		spotifyService.next();
		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	@GetMapping("/pause")
	public ResponseEntity<Map<String, String>> pause(OAuth2AuthenticationToken authentication) {
		spotifyService.pause();
		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	@GetMapping("/play")
	public ResponseEntity<Map<String, String>> play(OAuth2AuthenticationToken authentication,
			@RequestParam(defaultValue = "") String uri) {

		logger.debug("start play(): " + uri);

		spotifyService.play(uri);

		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	/*
	 * Play track from stored album and add following tracks to queue
	 */
	@GetMapping("/playalbumtrack")
	public ResponseEntity<Map<String, String>> playAlbumTrack(OAuth2AuthenticationToken authentication,
			@RequestParam(defaultValue = "") String uri) {

		logger.debug("start playAlbumTrack(): " + uri);

		spotifyService.playAlbumTrack(uri);
		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	@GetMapping("/playtrack")
	public ResponseEntity<Map<String, String>> playTrack(OAuth2AuthenticationToken authentication,
			@RequestParam(defaultValue = "") String uri) {

		logger.debug("start playTrack(): " + uri);

		spotifyService.playTrack(uri);
		return ResponseEntity.ok(Map.of("status", "ok"));
	}
}
