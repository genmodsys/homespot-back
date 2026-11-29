package at.modularsystems.homespot.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SpotifyAlbumResponse {

	public String name;
	public String uri;
	public Integer total_tracks;
	public Tracks tracks;
	public List<Artist> artists;
	
	@JsonProperty("release_date")
	public String releaseDate;
	
	public List<Image> images;

	public List<Copyright> copyrights;
	
	public static class Copyright {
		public String text;
		public String type;
	}

	
	public static class Image {
		public String url;
	}
	
	public static class Tracks {
		public Integer total;
		public List<Item> items;
	}
	
	public static class Artist {
		public String name;
	}
	
	public static class Item {
		public String name;
		public String uri;
		@JsonProperty("disc_number")
		public Integer discNumber;
		@JsonProperty("track_number")
		public Integer trackNumber;
		@JsonProperty("duration_ms")
		public Integer durationMs;
	}
	
	
}
