package com.shop.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.web.server.DelegatingServerAuthenticationEntryPoint;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationEntryPoint;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.csrf.ServerCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

	@Bean
	SecurityWebFilterChain chain(ServerHttpSecurity http, ReactiveClientRegistrationRepository registrations) {

		// Logout also ends the session at the identity provider (RP-initiated logout)
		var logout = new OidcClientInitiatedServerLogoutSuccessHandler(registrations);
		logout.setPostLogoutRedirectUri("{baseUrl}/");

		// API calls get 401 (the SPA redirects itself); everything else is redirected
		// to the login
		var entryPoint = new DelegatingServerAuthenticationEntryPoint(
				new DelegatingServerAuthenticationEntryPoint.DelegateEntry(
						ServerWebExchangeMatchers.pathMatchers("/api/**"),
						new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)));
		entryPoint.setDefaultEntryPoint(new RedirectServerAuthenticationEntryPoint("/oauth2/authorization/idp"));

		return http
				.authorizeExchange(
						a -> a.pathMatchers("/", "/index.html", "/assets/**", "/favicon.ico", "/actuator/health")
								.permitAll().anyExchange().authenticated())
				.oauth2Login(Customizer.withDefaults()).logout(l -> l.logoutSuccessHandler(logout))
				.exceptionHandling(e -> e.authenticationEntryPoint(entryPoint))
				.csrf(c -> c.csrfTokenRepository(CookieServerCsrfTokenRepository.withHttpOnlyFalse()) // XSRF-TOKEN
																										// cookie
						.csrfTokenRequestHandler(new ServerCsrfTokenRequestAttributeHandler())) // SPA sends the plain
																								// value
				.build();
	}

}
