package at.modularsystems.homespot.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import at.modularsystems.homespot.entity.Album;

@Service
public class CoverService {

	private final static Logger logger = LogManager.getLogger(CoverService.class);

	private final Path cacheDir = Paths.get("cache", "covers");

	public CoverService() throws IOException {
		Files.createDirectories(cacheDir);
	}

	public byte[] getCover(Album album) throws IOException {
		String filename = album.getId() + ".jpg";
		Path file = cacheDir.resolve(filename);

		if (Files.exists(file)) {
			return Files.readAllBytes(file);
		}
		logger.debug("cover new: " + album.getAlbum());
		try (InputStream in = URI.create(album.getCover()).toURL().openStream()) {

			Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
		}

		return Files.readAllBytes(file);
	}
}
