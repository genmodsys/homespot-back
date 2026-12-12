package at.modularsystems.homespot.service;

import java.time.Instant;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;

import at.modularsystems.homespot.security.SecurityConfig;

@Service
public class SpotifyAuthService {

	private final static Logger logger = LogManager.getLogger(SpotifyAuthService.class);

	private final OAuth2AuthorizedClientService clientService;

	public SpotifyAuthService(OAuth2AuthorizedClientService clientService) {
		this.clientService = clientService;
	}

	public boolean isLoggedIn() {
		boolean loggedIn = false;

		try {
			OAuth2AuthorizedClient client = clientService.loadAuthorizedClient("spotify",
					SecurityConfig.SPOTIFY_PRINCIPAL);

			if (client == null || client.getAccessToken() == null) {
				logger.trace("no authorizationCient");
			} else {
				OAuth2AccessToken token = client.getAccessToken();

				loggedIn = (token != null && token.getExpiresAt() != null
						&& token.getExpiresAt().isAfter(Instant.now()));
			}

		} catch (IllegalArgumentException e) {
			logger.debug("Unable to get auth status", e);
		}
		return loggedIn;
	}
}
