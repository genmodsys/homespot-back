package at.modularsystems.homespot.dto;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import at.modularsystems.homespot.entity.Album;
import at.modularsystems.homespot.entity.AlbumInfo;
import at.modularsystems.homespot.entity.Track;
import io.soabase.recordbuilder.core.RecordBuilder;

@RecordBuilder
public record AlbumDto(Long id, String artist, String album, String uri, String cover, String releaseDate,
		String addedAt, String genre, Integer rating, boolean inlibrary, String copyright, String copyrightType,
		List<TrackDto> tracks) {

	private final static Logger logger = LogManager.getLogger(AlbumDto.class);

	public static AlbumDto entityToDto(Album album) {

		AlbumInfo info = album.getAlbumInfo();
		Integer rating = 0;
		String genre = "";
		if (info != null) {
			rating = info.getRating();
			genre = info.getGenre();
		}
		List<Track> tracks = album.getTracks();
		List<TrackDto> dtoList = tracks.stream().map(TrackDto::entityToDto).toList();

		AlbumDto albumDto = AlbumDtoBuilder.builder().id(album.getId())
				.artist(album.getArtist())
				.album(album.getAlbum())
				.uri(album.getUri())
				.cover(album.getCover())
				.copyright(album.getCopyright())
				.releaseDate(album.getReleaseDate())
				.addedAt(album.getAddedAt())
				.genre(genre)
				.rating(rating)
				.inlibrary(album.getId() != null)
				.tracks(dtoList).build();

		return albumDto;
	}

	public Album toEntity() {
		Album entity = new Album();
		logger.debug("set addedAt: " + addedAt);
		entity.setAddedAt(addedAt);
		entity.setAlbum(album);
		entity.setArtist(artist);

		entity.setCopyright(copyright);
		entity.setCopyrightType(copyrightType);
		entity.setCover(cover);
		entity.setTracks(null);

		entity.setReleaseDate(releaseDate);
		entity.setUri(uri);

		return entity;
	}

}
