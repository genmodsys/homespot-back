package at.modularsystems.homespot.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import at.modularsystems.homespot.HomespotApplication;
import at.modularsystems.homespot.controller.SpotifyController;

@Configuration
@EnableScheduling
public class SecurityConfig {

	public static final String SPOTIFY_PRINCIPAL = "spotify-server";
	private final static Logger logger = LogManager.getLogger(SpotifyController.class);

	private OAuth2AuthorizedClientService clientService;

	private Instant oldAccessTokenExpiration = Instant.now();

	@Scheduled(fixedRate = 30000)
	public void keepAccesTokenAlive() {
		if (clientService == null) {
			logger.info("client is null");
			return;
		}

		try {

			OAuth2AuthorizedClient client = clientService.loadAuthorizedClient("spotify",
					SecurityConfig.SPOTIFY_PRINCIPAL);
			if (client == null) {
				logger.info("No authorized client found.");
				return;
			}
			OAuth2AccessToken accessToken = client.getAccessToken();

			Instant expiresAt = accessToken.getExpiresAt();

			if (expiresAt.isAfter(oldAccessTokenExpiration)) {
				logger.info("oldExpiresAt: {}", oldAccessTokenExpiration);
				logger.info("expiresAt: {}", expiresAt);
				oldAccessTokenExpiration = expiresAt;
			}
		} catch (Exception e) {
			logger.error("keepAccesTokenAlive - Error checking auth status: {}", e.getMessage());
		}
	}

	@Bean
	OAuth2AuthorizedClientManager authorizedClientManager(ClientRegistrationRepository clientRegistrationRepository,
			OAuth2AuthorizedClientService authorizedClientService) {

		OAuth2AuthorizedClientProvider authorizedClientProvider = OAuth2AuthorizedClientProviderBuilder.builder()
				.authorizationCode().refreshToken().build();

		AuthorizedClientServiceOAuth2AuthorizedClientManager manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(
				clientRegistrationRepository, authorizedClientService);

		manager.setAuthorizedClientProvider(authorizedClientProvider);
		logger.debug("manager: " + manager);
		return manager;
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http, OAuth2AuthorizedClientService clientService) throws Exception {

		http.cors(cors -> {
		}).csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth -> auth

				.requestMatchers("/", "/error", "/home", "/auth/status",
						// OAuth2 Login
						"/oauth2/**", "/login/**", "/settings/**")
				.permitAll()

				.requestMatchers("/sp/**").permitAll().anyRequest().permitAll())
				.oauth2Login(oauth -> oauth.successHandler((request, response, authentication) -> {
					OAuth2AuthenticationToken oauthAuthentication = (OAuth2AuthenticationToken) authentication;

					String registrationId = oauthAuthentication.getAuthorizedClientRegistrationId();
					String browserPrincipal = oauthAuthentication.getName();

					OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(registrationId,
							browserPrincipal);

					if (client != null) {
						clientService.saveAuthorizedClient(client, createServerAuthentication());
						this.clientService = clientService;
					}

					logger.debug("send redirect: " + HomespotApplication.redirectionUrl);
					response.sendRedirect(HomespotApplication.redirectionUrl);
				}));

		return http.build();
	}

	/**
	 * Fixed principal for all clients.
	 */
	public static Authentication createServerAuthentication() {
		return new UsernamePasswordAuthenticationToken(SPOTIFY_PRINCIPAL, null, Collections.emptyList());
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {

		CorsConfiguration config = new CorsConfiguration();

		config.setAllowedOriginPatterns(List.of(HomespotApplication.corsAllow, HomespotApplication.redirectionUrl));

		config.setAllowedMethods(List.of("*"));
		config.setAllowedHeaders(List.of("*"));
		config.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

		source.registerCorsConfiguration("/**", config);

		return source;
	}
}