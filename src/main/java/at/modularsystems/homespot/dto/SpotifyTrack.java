package at.modularsystems.homespot.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SpotifyTrack {
	public String id;
	public String name;
	@JsonProperty("track_number")
	public Integer trackNumber;
	@JsonProperty("disc_number")
	public Integer discNumber;
	@JsonProperty("duration_ms")
	public Integer durationMs;
	public String uri;
	
	public List<Artist> artists;

	
	public static class Artist {
		public String name;
	}

	public SpotifyTrack() {
	}
	
	public TrackDto toDto() {
		TrackDto trackDto = TrackDtoBuilder.builder().discNumber(discNumber).durationMs(durationMs).name(name)
				.spotifyId(id).trackNumber(trackNumber).uri(uri).build();
		return trackDto;
	}

	@Override
	public String toString() {
		return "SpotifyTrack [id=" + id + ", name=" + name + ", trackNumber=" + trackNumber + ", discNumber="
				+ discNumber + ", durationMs=" + durationMs + ", uri=" + uri + "]";
	}
}