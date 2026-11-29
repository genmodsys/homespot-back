package at.modularsystems.homespot.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import at.modularsystems.homespot.dto.AlbumInfoDto;
import at.modularsystems.homespot.entity.Album;
import at.modularsystems.homespot.entity.AlbumInfo;
import at.modularsystems.homespot.repository.AlbumInfoRepository;
import at.modularsystems.homespot.repository.AlbumRepository;

@Service
public class AlbumInfoService {

	private final static Logger logger = LogManager.getLogger(AlbumInfoService.class);

	private final AlbumInfoRepository albumInfoRepository;
	private final AlbumRepository albumRepository;

	public AlbumInfoService(AlbumInfoRepository albumInfoRepository, AlbumRepository albumRepository) {
		this.albumInfoRepository = albumInfoRepository;
		this.albumRepository = albumRepository;
	}

	public AlbumInfoDto get(Long albumId) {

		return albumInfoRepository.findByAlbumId(albumId)
				.map(info -> new AlbumInfoDto(info.getGenre(), info.getRating())).orElse(new AlbumInfoDto(null, -1));
	}

	public AlbumInfoDto save(Long albumId, AlbumInfoDto dto) {
		logger.debug("save album info: " + albumId + " - " + dto);
		Album album = albumRepository.findById(albumId)
				.orElseThrow(() -> new IllegalArgumentException("Album not found: " + albumId));

		AlbumInfo info = albumInfoRepository.findByAlbumId(albumId).orElseGet(() -> {
			logger.debug("Creating new AlbumInfo for album: " + albumId);
			AlbumInfo newInfo = new AlbumInfo();
			newInfo.setAlbum(album);
			album.setAlbumInfo(newInfo);
			return newInfo;
		});

		info.setGenre(dto.genre());
		info.setRating(dto.rating());
		
		albumRepository.save(album); 
		
		AlbumInfo saved = albumInfoRepository.save(info);

		return new AlbumInfoDto(saved.getGenre(), saved.getRating());
	}

}
