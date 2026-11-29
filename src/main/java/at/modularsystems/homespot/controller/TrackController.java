package at.modularsystems.homespot.controller;

import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.entity.Track;
import at.modularsystems.homespot.repository.TrackRepository;

@RestController
@RequestMapping("/tracks")
public class TrackController {

	private final static Logger logger = LogManager.getLogger(TrackController.class);

	@Autowired
	private TrackRepository trackRepository;

	@GetMapping("/{id}")
	public Track getTrack(@PathVariable String id) {
		logger.debug("getTrack: " + id);
		
		Optional<Track> ret = null;
		
		if (id.contains(":")) {
			ret = trackRepository.findByUri(id);
		} else {
			ret = trackRepository.findById(id);
		}

		logger.debug("track by Id: " + ret);
		return ret.orElse(null);
	}

	

}
