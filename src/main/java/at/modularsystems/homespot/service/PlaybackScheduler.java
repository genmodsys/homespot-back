
package at.modularsystems.homespot.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import at.modularsystems.homespot.entity.PlaybackSchedule;
import at.modularsystems.homespot.repository.PlaybackScheduleRepository;

@Component
public class PlaybackScheduler {

	private static final Logger logger = LoggerFactory.getLogger(PlaybackScheduler.class);

	private final PlaybackScheduleRepository playbackScheduleRepository;
	private final SpotifyService spotifyService;

	public PlaybackScheduler(PlaybackScheduleRepository repository, SpotifyService spotifyService) {
		this.playbackScheduleRepository = repository;
		this.spotifyService = spotifyService;
	}

	@Scheduled(cron = "0 * * * * *")
	@Transactional
	public void checkPlaybackSchedule() {
		LocalDateTime now = LocalDateTime.now();
		LocalDate today = now.toLocalDate();

		Optional<PlaybackSchedule> byDayOfWeek = playbackScheduleRepository.findByDayOfWeek(now.getDayOfWeek());
		PlaybackSchedule playbackSchedule = byDayOfWeek.get();
		if (playbackSchedule.getTime().getHour() == now.getHour()) {
			if (playbackSchedule.getTime().getMinute() == now.getMinute()) {
				logger.debug("match minute: " + playbackSchedule.getTime().getMinute());
				if (playbackSchedule.isActive()) {
					String uri = playbackSchedule.getAlbumUri();
					logger.debug("uri: " + uri);
					if (uri == null) {
						spotifyService.play("");
					} else {
						spotifyService.play(uri);
					}
				} else {
					logger.debug("entry disabled");
				}

			}
		}

	}
}
