package at.modularsystems.homespot.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SpotifyDevicesResponse {

	public List<Item> devices;

	
	public static class Item {
		public String id;
		@JsonProperty("is_restricted")
		public Boolean isRestricted;
		public String name;
		public String type;
	}
}
