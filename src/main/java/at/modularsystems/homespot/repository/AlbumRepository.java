package at.modularsystems.homespot.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.modularsystems.homespot.entity.Album;

public interface AlbumRepository extends JpaRepository<Album, Long>, JpaSpecificationExecutor<Album> {

	Optional<Album> findById(String id);
	Optional<Album> findByUri(String uri);
	boolean existsByUri(String uri);
	
    List<Album> findByArtistContainingIgnoreCase(String artist);


	@Query("""
			    SELECT a FROM Album a
			    WHERE LOWER(a.album) LIKE LOWER(CONCAT('%', :term, '%'))
			       OR LOWER(a.artist) LIKE LOWER(CONCAT('%', :term, '%'))
			       OR LOWER(a.copyright) LIKE LOWER(CONCAT('%', :term, '%'))
			""")
	List<Album> search(@Param("term") String term);

}
