package at.modularsystems.homespot.controller;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import at.modularsystems.homespot.dto.AlbumDto;
import at.modularsystems.homespot.entity.Album;
import at.modularsystems.homespot.repository.AlbumRepository;
import at.modularsystems.homespot.repository.AlbumSpecification;
import at.modularsystems.homespot.service.CoverService;
import at.modularsystems.homespot.service.MusicMapService;
import at.modularsystems.homespot.service.SpotifyService;
import at.modularsystems.homespot.util.NumberUtil;

@RestController
public class AlbumController {

	private AlbumRepository albumRepository;

	CoverService coverService;

	private SpotifyService spotifyService;
	private MusicMapService musicMapService;

	private final static Logger logger = LogManager.getLogger(AlbumController.class);

	public AlbumController(CoverService coverService, AlbumRepository albumRepository, SpotifyService spotifyService) {
		this.coverService = coverService;
		this.albumRepository = albumRepository;
		this.spotifyService = spotifyService;
		this.musicMapService = new MusicMapService(albumRepository);
	}

	@GetMapping("/albums/similar/{artistName}")
	public List<AlbumDto> findSimilarArtists(@PathVariable String artistName) {
		logger.debug("findSimilarArtists: {}", artistName);
		List<AlbumDto> similarArtistAlbums = new ArrayList<>();
		try {
			similarArtistAlbums = musicMapService.findSimilarArtistAlbums(artistName);
			logger.debug("found similar artistAlbums: " + similarArtistAlbums);

		} catch (ResponseStatusException e) {
			logger.debug("ERROR retrieving result from music-map");
		}
		return similarArtistAlbums;
	}

	@PutMapping("/albums/tracks")
	public AlbumDto addTracksToAlbum(@RequestParam String uri) {
		return spotifyService.addTracksToAlbum(uri);
	}

	@DeleteMapping("/albums/{id}")
	public ResponseEntity<Void> deleteAlbum(@PathVariable Long id) {

		logger.debug("deleteAlbum: {}", id);

		Optional<Album> album = albumRepository.findById(id);

		if (album.isPresent()) {
			albumRepository.delete(album.get());
			albumRepository.flush();
			logger.debug("Album deleted: {}", id);
		} else {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}

	@GetMapping("/")
	public ResponseEntity<Map<String, String>> index() {
		logger.debug("call root directory");
		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	@GetMapping("/home")
	public ResponseEntity<Map<String, String>> home() {
		logger.debug("home()");
		return ResponseEntity.ok(Map.of("status", "ok"));
	}

	@GetMapping("/albums/{id}/cover")
	public ResponseEntity<byte[]> cover(@PathVariable Long id) throws IOException {
		Album album = albumRepository.findById(id).orElseThrow();

		byte[] image = coverService.getCover(album);

		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
				.cacheControl(CacheControl.maxAge(Duration.ofDays(30))).body(image);
	}

	@GetMapping("/albums/{id}")
	public AlbumDto findById(@PathVariable String id) {
		logger.debug("findById: " + id);
		return findAlbumByUriOrId(id);
	}

	public AlbumDto findAlbumByUriOrId(String id) {

	    Optional<Album> album = findAlbum(id);

	    if (album.isPresent()) {
	        return AlbumDto.entityToDto(album.get());
	    }

	    if (id.contains(":")) {
	        logger.debug("search and return as stub: {}", id);
	        return spotifyService.getAlbumStub(id);
	    }

	    return AlbumDto.entityToDto(new Album());
	}

	private Optional<Album> findAlbum(String id) {
		 Optional<Album> album;
		 
	    if (id.contains(":")) {
	        album = albumRepository.findByUri(id);
	    } else {
	    	// easier for testing
	    	Long longId = NumberUtil.toLong(id);
	 	    if( longId != null) {
	 	    	album = albumRepository.findById(longId);
	 	    } else {
	 	    	album = Optional.empty();
	 	    }	 	            
	    }
	    return album;
	   
	}
	
	// no trailing slash for routing
	@GetMapping("/albums")
	public List<AlbumDto> getAlbums(@RequestParam(defaultValue = "") String name) {
		logger.debug("getAlbums()");
		List<Album> albums;

		Sort sort = Sort.by(Sort.Direction.DESC, "addedAt");
		// Sort sort = Sort.by(Sort.Direction.ASC, "artist","album");

		if (name.isEmpty()) {
			albums = albumRepository.findAll(sort);
		} else {
			albums = albumRepository.findAll(AlbumSpecification.containsText(name), sort);
		}

		logger.debug("END getAlbums(): " + albums.size());
		List<AlbumDto> list = albums.stream().map(AlbumDto::entityToDto).toList();
		return list;
	}

}
