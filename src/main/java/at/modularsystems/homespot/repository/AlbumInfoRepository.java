package at.modularsystems.homespot.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.modularsystems.homespot.entity.AlbumInfo;

public interface AlbumInfoRepository extends JpaRepository<AlbumInfo, Long> {

	Optional<AlbumInfo> findByAlbumId(Long albumId);

}
