package at.modularsystems.homespot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.entity.DeviceSetting;
import at.modularsystems.homespot.repository.DeviceSettingRepository;
import at.modularsystems.homespot.service.SpotifyService;

@RestController
@RequestMapping("/settings/device")
public class DeviceSettingController {

	private final DeviceSettingRepository repository;
	private SpotifyService spotifyService;

	public DeviceSettingController(DeviceSettingRepository repository, SpotifyService spotifyService) {
		this.repository = repository;
		this.spotifyService = spotifyService;
	}

	@GetMapping
	public DeviceSetting get() {
		return repository.findById(1L).orElse(new DeviceSetting());
	}

	@PutMapping
	public DeviceSetting save(@RequestBody DeviceSetting setting) {

		DeviceSetting entity = repository.findById(1L).orElse(new DeviceSetting());

		entity.setDeviceId(setting.getDeviceId());
		entity.setDeviceName(setting.getDeviceName());
		
		DeviceSetting newSetting = repository.save(entity);
		
		spotifyService.activateDevice();
		spotifyService.play(null);
		
		return newSetting;
	}
}
