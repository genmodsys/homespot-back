package at.modularsystems.homespot.controller;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.entity.SleepSchedule;
import at.modularsystems.homespot.repository.SleepScheduleRepository;

@RestController
@RequestMapping("/settings/sleep")
public class SleepScheduleController {
	private final static Logger logger = LogManager.getLogger(SleepScheduleController.class);

	private final SleepScheduleRepository sleepScheduleRepository;
	
	public SleepScheduleController(SleepScheduleRepository sleepScheduleRepository) {
		this.sleepScheduleRepository = sleepScheduleRepository;
	}
	
	@GetMapping
	public SleepSchedule get() {
		SleepSchedule schedule = sleepScheduleRepository.findById(1L).orElse(new SleepSchedule());
		return schedule;
	}
	
	@PutMapping
	public SleepSchedule save(@RequestBody SleepSchedule schedule) {

		 SleepSchedule entity = sleepScheduleRepository.findById(1L).orElse(new SleepSchedule());

		 LocalDateTime truncated = schedule.getSleepTime().truncatedTo(ChronoUnit.MINUTES);
		 
		 entity.setActive(schedule.isActive());
		 entity.setSleepTime(truncated);
		 
		 SleepSchedule newSchedule = sleepScheduleRepository.save(entity);
		
		return newSchedule;
	}
	
	
}
