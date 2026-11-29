package at.modularsystems.homespot.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.modularsystems.homespot.entity.Track;

public interface TrackRepository extends JpaRepository<Track, Long> {

	Optional<Track> findById(String id);

	Optional<Track> findByUri(String uri);

	boolean existsByUri(String uri);

	List<Track> findByName(String name);

}
