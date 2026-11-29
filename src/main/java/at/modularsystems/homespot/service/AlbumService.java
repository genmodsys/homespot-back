package at.modularsystems.homespot.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import at.modularsystems.homespot.repository.AlbumRepository;

@Service
public class AlbumService {

	private final static Logger logger = LogManager.getLogger(AlbumService.class);

	@Autowired
	private AlbumRepository albumRepository;

}
