package at.modularsystems.homespot.dto;

import java.util.List;

public class SpotifyPlaylistsResponse {

	private List<SpotifyPlaylist> items;

	private int total;

	public int getTotal() {
		return total;
	}

	public List<SpotifyPlaylist> getItems() {
		return items;
	}

	public static class SpotifyPlaylist {
		private String description;
		private String name;
		private String uri;
		private String href;
		private String id;
		private List<Image> images;
		private Track tracks;
		private Track items;
		private String type;

		public String getName() {
			return name;
		}

		public String getDescription() {
			return description;
		}

		public List<Image> getImages() {
			return images;
		}

		public String getUri() {
			return uri;
		}

		public Track getTracks() {
			return tracks;
		}

		public String getType() {
			return type;
		}

		public Track getItems() {
			return items;
		}

		public String getId() {
			return id;
		}

		public String getHref() {
			return href;
		}
	}

	public static class Track {
		private String href;
		private int total;

		public String getHref() {
			return href;
		}

		public int getTotal() {
			return total;
		}

	}

	public static class Image {
		private String url;

		public String getUrl() {
			return url;
		}
	}
}
