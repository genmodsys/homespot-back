package at.modularsystems.homespot.mapper;

import at.modularsystems.homespot.dto.SpotifyPlaylistsResponse;
import at.modularsystems.homespot.entity.Playlist;

public class PlaylistMapper {

	public static Playlist toEntity(SpotifyPlaylistsResponse.SpotifyPlaylist spotifyPlaylist) {
		
		if(spotifyPlaylist == null) {
			return null;
		}
		
		Playlist playlist = new Playlist();
		playlist.setSpotifyId(spotifyPlaylist.getId());
		playlist.setDescription(spotifyPlaylist.getDescription());
		playlist.setHref(spotifyPlaylist.getHref());
		
		if(spotifyPlaylist.getImages() != null && !spotifyPlaylist.getImages().isEmpty()) {
			playlist.setImage(spotifyPlaylist.getImages().get(0).getUrl());

		}
		
		return playlist;
	}
}
