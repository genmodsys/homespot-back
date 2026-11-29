package at.modularsystems.homespot.dto;

import java.util.List;

public class SpotifyAlbumsResponse {
	
	public static class Album {
		private List<Artist> artists;
		private List<Copyright> copyrights;
		private List<Image> images;
		private String name;
		private String release_date;
		private String uri;
		
		public List<Artist> getArtists() {
			return artists;
		}

		public List<Copyright> getCopyrights() {
			return copyrights;
		}

		public List<Image> getImages() {
			return images;
		}

		public String getName() {
			return name;
		}
		public String getRelease_date() {
			return release_date;
		}
		public String getUri() {
			return uri;
		}
	}

	public static class Artist {
		private String name;

		public String getName() {
			return name;
		}
	}

	public static class Copyright {
		private String text;

		private String type;

		public String getText() {
			return text;
		}

		public String getType() {
			return type;
		}
	}

	public static class Image {
		private String url;

		public String getUrl() {
			return url;
		}
	}

	public static class Item {
		
		private String added_at;
		private Album album;

		public String getAdded_at() {
			return added_at;
		}

		public Album getAlbum() {
			return album;
		}
	}

	private List<Item> items;

	private int total;

	public List<Item> getItems() {
		return items;
	}

	public int getTotal() {
		return total;
	}
}
