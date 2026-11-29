package at.modularsystems.homespot.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SpotifyQueue {

	private SpotifyTrack currentlyPlaying;
	private List<QueueTrack> queue;
	

	public SpotifyTrack getCurrentlyPlaying() {
		return currentlyPlaying;
	}


	public void setCurrentlyPlaying(SpotifyTrack currentlyPlaying) {
		this.currentlyPlaying = currentlyPlaying;
	}


	public List<QueueTrack> getQueue() {
		return queue;
	}


	public void setQueue(List<QueueTrack> queue) {
		this.queue = queue;
	}


	public static class QueueTrack {
		private String id;
		private String name;
		@JsonProperty("track_number")
		private Integer trackNumber;
		@JsonProperty("disc_number")
		private Integer discNumber;
		@JsonProperty("duration_ms")
		private Integer durationMs;
		private String uri;


		public List<Artist> artists;

		public String getArtist() {
			String ret = "";
			if(artists != null && artists.size()>0) {
				ret = artists.get(0).name;
			}
			return ret;
		}
		
		public static class Artist {
			public String name;
		}
		
		
		
		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public Integer getTrackNumber() {
			return trackNumber;
		}

		public void setTrackNumber(Integer trackNumber) {
			this.trackNumber = trackNumber;
		}

		public Integer getDiscNumber() {
			return discNumber;
		}

		public void setDiscNumber(Integer discNumber) {
			this.discNumber = discNumber;
		}

		public Integer getDurationMs() {
			return durationMs;
		}

		public void setDurationMs(Integer durationMs) {
			this.durationMs = durationMs;
		}

		public String getUri() {
			return uri;
		}

		public void setUri(String uri) {
			this.uri = uri;
		}

		public TrackDto toDto() {
			TrackDto trackDto = TrackDtoBuilder.builder().discNumber(discNumber).durationMs(durationMs)
					.name(name)
					.artist(getArtist())
					.spotifyId(id).trackNumber(trackNumber).uri(uri).build();
			return trackDto;
		}

		@Override
		public String toString() {
			return "SpotifyTrack [id=" + id + ", name=" + name + ", trackNumber=" + trackNumber + ", discNumber="
					+ discNumber + ", durationMs=" + durationMs + ", uri=" + uri + "]";
		}
	}

	
}
