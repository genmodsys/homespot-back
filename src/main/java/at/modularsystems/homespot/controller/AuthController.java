package at.modularsystems.homespot.controller;

import java.time.Instant;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.security.SecurityConfig;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final static Logger logger = LogManager.getLogger(AuthController.class);
	
	 private final OAuth2AuthorizedClientService clientService;

	    public AuthController(OAuth2AuthorizedClientService clientService) {
	        this.clientService = clientService;
	    }

	    @GetMapping("/status")
	    public Map<String, Boolean> getStatus() {
	    	
	        try {
	            OAuth2AuthorizedClient client = clientService.loadAuthorizedClient("spotify", SecurityConfig.SPOTIFY_PRINCIPAL);
	            if(client == null) {
	            	return Map.of("loggedIn", false);
	            }
	            OAuth2AccessToken accessToken = client.getAccessToken();
	            Instant expiresAt = accessToken.getExpiresAt();
	            logger.debug("expires: " + expiresAt);
	            return Map.of("loggedIn", true);
	        } catch (IllegalArgumentException e) {
	            return Map.of("loggedIn", false);
	        }
	    }

	
}
