
package at.modularsystems.homespot.service;

import java.time.DayOfWeek;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.modularsystems.homespot.entity.PlaybackSchedule;
import at.modularsystems.homespot.repository.PlaybackScheduleRepository;

@Service
public class PlaybackScheduleService implements CommandLineRunner {

	private final static Logger logger = LogManager.getLogger(PlaybackScheduleService.class);

	private final PlaybackScheduleRepository playbackScheduleRepository;

	public PlaybackScheduleService(PlaybackScheduleRepository repository) {
		this.playbackScheduleRepository = repository;
	}

	// init schedule with missing weekdays
	@Override
	@Transactional
	public void run(String... args) {
		for (DayOfWeek day : DayOfWeek.values()) {
			playbackScheduleRepository.findByDayOfWeek(day).orElseGet(() -> {
				PlaybackSchedule schedule = new PlaybackSchedule();
				schedule.setDayOfWeek(day);
				PlaybackSchedule save = playbackScheduleRepository.save(schedule);
				return save;
			});
		}
	}

	public List<PlaybackSchedule> findAll() {
		List<PlaybackSchedule> list = playbackScheduleRepository.findAll();
		return list;
	}

	@Transactional
	public List<PlaybackSchedule> saveAll(List<PlaybackSchedule> schedules) {

		for (PlaybackSchedule schedule : schedules) {
			if (schedule.getDayOfWeek() == null || schedule.getTime() == null) {
				throw new IllegalArgumentException("Weekday and time must not be null");
			}

			PlaybackSchedule existing = playbackScheduleRepository.findByDayOfWeek(schedule.getDayOfWeek())
					.orElseThrow(() -> new IllegalArgumentException("no entry for weekday"));

			existing.setTime(schedule.getTime());
			existing.setActive(schedule.isActive());
			existing.setAlbumUri(schedule.getAlbumUri());
		}

		return playbackScheduleRepository.findAll();
	}
}
