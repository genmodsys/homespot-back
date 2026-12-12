package at.modularsystems.homespot.controller;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.service.SpotifyAuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final static Logger logger = LogManager.getLogger(AuthController.class);

	private final SpotifyAuthService authService;

	public AuthController(SpotifyAuthService authService) {
		this.authService = authService;
	}

	@GetMapping("/status")
	public Map<String, Boolean> getStatus() {
		return Map.of("loggedIn", authService.isLoggedIn());
	}

}
