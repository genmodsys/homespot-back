package at.modularsystems.homespot.dto;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import at.modularsystems.homespot.entity.Track;
import io.soabase.recordbuilder.core.RecordBuilder;

@RecordBuilder
public record TrackDto(String spotifyId, String name, Integer discNumber, Integer trackNumber, 
		Integer durationMs,
		String uri, String artist) {

	private final static Logger logger = LogManager.getLogger(TrackDto.class);

	
	public static TrackDto entityToDto(Track track) {
		TrackDto trackDto = TrackDtoBuilder.builder().discNumber(track.getDiscNumber())
				.trackNumber(track.getTrackNumber())
				.durationMs(track.getDurationMs())
				.name(track.getName())
				.artist(track.getAlbum().getArtist())
				.spotifyId(track.getSpotifyId())
				.uri(track.getUri()).build();

		return trackDto;
	}

	public static TrackDto spotifyToDto(SpotifyAlbumResponse.Item track) {
		TrackDto trackDto = TrackDtoBuilder.builder().name(track.name)
				.uri(track.uri).discNumber(track.discNumber).trackNumber(track.trackNumber)
				.durationMs(track.durationMs).build();

		
		return trackDto;
	}
	
	public Track toEntity() {
		Track track = new Track();
		track.setDiscNumber(discNumber);
		track.setDurationMs(durationMs);
		track.setName(name);
		track.setSpotifyId(uri);
		track.setUri(uri);
		track.setTrackNumber(trackNumber);
		
		logger.debug("converted entity: " + track);
		return track;
	}
}
