package at.modularsystems.homespot.service;

import java.time.LocalDateTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import at.modularsystems.homespot.entity.SleepSchedule;
import at.modularsystems.homespot.repository.SleepScheduleRepository;

@Component
public class SleepSchedulerService {

	private final static Logger logger = LogManager.getLogger(SleepSchedulerService.class);

	private final SpotifyService spotifyService;

	private final SleepScheduleRepository sleepScheduleRepository;

	private final SpotifyAuthService authService;

	public SleepSchedulerService(SpotifyService spotifyService, SleepScheduleRepository sleepScheduleRepository,
			SpotifyAuthService authService) {
		this.sleepScheduleRepository = sleepScheduleRepository;
		this.spotifyService = spotifyService;
		this.authService = authService;
	}

	@Scheduled(cron = "0 * * * * *")
	public void checkSleepSchedule() {

		LocalDateTime now = LocalDateTime.now();
		SleepSchedule sleepEntry = sleepScheduleRepository.findById(1L).orElse(new SleepSchedule());

		if (sleepEntry.isActive() && sleepEntry.getSleepTime() != null && sleepEntry.getSleepTime().isBefore(now)) {

			logger.debug("found active sleep time: " + sleepEntry);
			
			//whether logged in or not, deactivate to keep from running endlessly
			sleepEntry.setLastRunTime(now);
			sleepEntry.setActive(false);
			sleepScheduleRepository.delete(sleepEntry);
			if (!authService.isLoggedIn()) {
				logger.debug("Ignore sleep scheduler. Spotify not logged in.");
			} else {
				logger.debug("stop playback");
				
				spotifyService.pause();	
			}
		}

	}

}
