package at.modularsystems.homespot.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import at.modularsystems.homespot.entity.Album;
import at.modularsystems.homespot.entity.Track;
import at.modularsystems.homespot.repository.TrackRepository;

@Service
public class TrackService {

	private final static Logger logger = LogManager.getLogger(TrackService.class);

	private final TrackRepository trackRepository;

	public TrackService(TrackRepository trackRepository) {
		this.trackRepository = trackRepository;
	}

	public List<Track> getTrackWithFollowing(String id) {
		Optional<Track> foundTrack = findByUriOrId(id);

		if (foundTrack.isEmpty()) {
			return Collections.emptyList();
		}
		Track track = foundTrack.get();

		Album album = track.getAlbum();
		List<Track> tracks = album.getTracks();

		List<Track> collect = tracks.stream()
				.filter(t -> t.getDiscNumber() > track.getDiscNumber()
						|| (t.getDiscNumber() == track.getDiscNumber() && t.getTrackNumber() >= track.getTrackNumber()))
				.collect(Collectors.toList());

		logger.debug("returning getTrackWithFollowing size: " + collect.size());
		return collect;
	}

	public Optional<Track> findByUriOrId(String id) {
		logger.debug("findByUriOrId: " + id);

		Optional<Track> track = null;

		if (id.contains(":")) {
			track = trackRepository.findByUri(id);
		} else {
			track = trackRepository.findById(id);
		}
		logger.debug("found; " + track);

		return track;

	}
}
