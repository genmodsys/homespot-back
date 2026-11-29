
package at.modularsystems.homespot.controller;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.entity.PlaybackSchedule;
import at.modularsystems.homespot.service.PlaybackScheduleService;

@RestController
@RequestMapping("/settings/playback")
public class PlaybackScheduleController {

	private final static Logger logger = LogManager.getLogger(PlaybackScheduleController.class);

    private final PlaybackScheduleService playbackScheduleService;

    public PlaybackScheduleController(PlaybackScheduleService service) {
        this.playbackScheduleService = service;
    }

    @GetMapping
    public List<PlaybackSchedule> getSettings() {
    	logger.debug("start getSettings");
        List<PlaybackSchedule> list = playbackScheduleService.findAll();
        logger.debug("end getSettings");
        return list;
    }

    @PutMapping
    public List<PlaybackSchedule> saveSettings(
            @RequestBody List<PlaybackSchedule> schedules) {
        return playbackScheduleService.saveAll(schedules);
    }
}
