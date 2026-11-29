package at.modularsystems.homespot.mapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import at.modularsystems.homespot.dto.CurrentlyPlayingDto;
import tools.jackson.databind.JsonNode;

public class CurrentlyPlayingMapper {
	
	private final static Logger logger = LogManager.getLogger(CurrentlyPlayingMapper.class);


	public static CurrentlyPlayingDto toDto(JsonNode root) {
		CurrentlyPlayingDto dto = new CurrentlyPlayingDto();
		if (root == null) {
			return dto;
		}
			
		dto.setProgressMs(root.get("progress_ms").asLong());
		dto.setPlaying(root.get("is_playing").asBoolean());

		JsonNode item = root.get("item");

		dto.setTrack(item.get("name").asText());
		dto.setAlbum(item.get("album").get("name").asText());
		dto.setArtist(item.get("artists").get(0).get("name").asText());
		dto.setDurationMs(item.get("duration_ms").asLong());

		JsonNode jsonNode = item.get("album").get("images").get(0);
		dto.setImage(jsonNode.get("url").asText());
		
		String trackUri = item.get("uri").asText();
		dto.setTrackUri(trackUri);
		
		String albumUri = item.get("album").get("uri").asText();
		dto.setAlbumUri(albumUri);
		return dto;
	}
}
