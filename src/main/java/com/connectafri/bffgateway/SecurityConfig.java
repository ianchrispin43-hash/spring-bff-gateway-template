package com.connectafri.bffgateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

	@Bean
	public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
		http
				.authorizeExchange(exchanges -> exchanges
						// Allow React to load without forcing a login immediately
						.pathMatchers("/", "/*.html", "/*.js", "/*.css").permitAll()
						// All other API routes require authentication
						.anyExchange().authenticated()
				)
				// Enable OAuth2 Login with Keycloak
				.oauth2Login(Customizer.withDefaults())
				.csrf(csrf -> csrf
						// Crucial for React: Sends the CSRF token in an accessible cookie
						.csrfTokenRepository(CookieServerCsrfTokenRepository.withHttpOnlyFalse())
				);
		return http.build();
	}
}