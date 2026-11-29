package at.modularsystems.homespot.mapper;

import java.util.stream.Collectors;

import at.modularsystems.homespot.dto.SpotifyAlbumsResponse;
import at.modularsystems.homespot.entity.Album;

public class AlbumSpotifyMapper {

    public static Album toEntity(SpotifyAlbumsResponse.Album spotifyAlbum) {

        if (spotifyAlbum == null) {
            return null;
        }

        Album album = new Album();

        album.setAlbum(spotifyAlbum.getName());

        // Artists zusammenführen
        if (spotifyAlbum.getArtists() != null) {
            String artists = spotifyAlbum.getArtists().stream()
                    .map(SpotifyAlbumsResponse.Artist::getName)
                    .collect(Collectors.joining(", "));
            album.setArtist(artists);
        }

        // Cover (only first)
        if (spotifyAlbum.getImages() != null && !spotifyAlbum.getImages().isEmpty()) {
            album.setCover(spotifyAlbum.getImages().get(0).getUrl());
        }

        album.setUri(spotifyAlbum.getUri());

        if (spotifyAlbum.getCopyrights() != null && !spotifyAlbum.getCopyrights().isEmpty()) {
            SpotifyAlbumsResponse.Copyright c = spotifyAlbum.getCopyrights().get(0);
            album.setCopyright(c.getText());
            album.setCopyrightType(c.getType());
        }

        album.setReleaseDate(spotifyAlbum.getRelease_date());
        

        return album;
    }
}
