package at.modularsystems.homespot.dto;

public class CurrentlyPlayingDto {
	private String artist;
	private String track;
	private String album;
	private long progressMs;
	private long durationMs;
	private boolean isPlaying;
	private String image;
	private String albumUri;
	private String trackUri;
	
	public String getAlbumUri() {
		return albumUri;
	}
	public void setAlbumUri(String albumUri) {
		this.albumUri = albumUri;
	}
	public String getArtist() {
		return artist;
	}
	
	@Override
	public String toString() {
		return "CurrentlyPlayingDto [artist=" + artist + ", track=" + track + ", album=" + album + ", albumUri="
				+ albumUri + ", progressMs=" + progressMs + ", durationMs=" + durationMs + ", isPlaying=" + isPlaying
				+ ", image=" + image + "]";
	}
	public void setArtist(String artist) {
		this.artist = artist;
	}
	public String getTrack() {
		return track;
	}
	public void setTrack(String track) {
		this.track = track;
	}
	public String getAlbum() {
		return album;
	}
	public void setAlbum(String album) {
		this.album = album;
	}
	public long getProgressMs() {
		return progressMs;
	}
	public void setProgressMs(long progressMs) {
		this.progressMs = progressMs;
	}
	public long getDurationMs() {
		return durationMs;
	}
	public void setDurationMs(long durationMs) {
		this.durationMs = durationMs;
	}
	public boolean isPlaying() {
		return isPlaying;
	}
	public void setPlaying(boolean isPlaying) {
		this.isPlaying = isPlaying;
	}
	public void setImage(String asText) {
		this.image = asText;
	}
	public String getImage() {return image;}
	
	public void setTrackUri(String trackUri) {
		this.trackUri = trackUri;
	}
	public String getTrackUri() {
		return trackUri;
	}
}
