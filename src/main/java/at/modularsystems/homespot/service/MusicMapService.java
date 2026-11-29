package at.modularsystems.homespot.service;

import java.io.IOException;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import at.modularsystems.homespot.dto.AlbumDto;
import at.modularsystems.homespot.entity.Album;
import at.modularsystems.homespot.repository.AlbumRepository;

/*
 * Searches given artist name on
 * https://www.music-map.de/
 * and returns all matching albums in stored library
 */

@Service
public class MusicMapService {

	private final static Logger logger = LogManager.getLogger(MusicMapService.class);


	private AlbumRepository albumRepository;
	
	public MusicMapService(AlbumRepository albumRepository) {
		this.albumRepository = albumRepository;
	}
	
	// if more than one artist is to come
	public List<AlbumDto> findSimilarArtistAlbums(String artistName) {
		
		
		String first = artistName.split(",")[0];
		
		List<String> similarArtistNames = findSimilarArtistNames(first);
		Map<Long, Album> albums = new LinkedHashMap<>();

		for (String artist : similarArtistNames) {
			albumRepository.findByArtistContainingIgnoreCase(artist)
					.forEach(album -> albums.putIfAbsent(album.getId(), album));
		}

		 List<AlbumDto> list = albums.values().stream().map(AlbumDto::entityToDto).toList();
		 
		 return list;
	}

	public List<String> findSimilarArtistNames(String artistName) {
		URI uri = UriComponentsBuilder.fromUriString("https://www.music-map.de").pathSegment(artistName).build()
				.encode().toUri();

		final Document document;

		try {
			document = Jsoup.connect(uri.toString()).userAgent("Mozilla/5.0").timeout(5000).get();
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not load Music-Map", e);
		}
		document.select("#gnodMap a.S").forEach(element -> logger.debug("similar: " + element.text()));
		List<String> similarArtists = document.select("#gnodMap a.S").eachText();

		logger.debug("similarArtists: {}", similarArtists);
		return similarArtists;
	}
}
