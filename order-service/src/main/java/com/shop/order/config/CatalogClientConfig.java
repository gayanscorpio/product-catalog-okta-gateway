package com.shop.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.reactive.function.client.ServletOAuth2AuthorizedClientExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class CatalogClientConfig {

	/** Client Credentials manager that works outside of a user request. */
	@Bean
	OAuth2AuthorizedClientManager authorizedClientManager(ClientRegistrationRepository registrations,
			OAuth2AuthorizedClientService clients) {
		var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, clients);
		manager.setAuthorizedClientProvider(
				OAuth2AuthorizedClientProviderBuilder.builder().clientCredentials().build());
		return manager;
	}

	/** WebClient that fetches and refreshes the service token automatically. */
	@Bean
	WebClient catalogWebClient(OAuth2AuthorizedClientManager manager, @Value("${catalog.url}") String baseUrl) {
		var oauth = new ServletOAuth2AuthorizedClientExchangeFilterFunction(manager);
		oauth.setDefaultClientRegistrationId("catalog-client");
		return WebClient.builder().baseUrl(baseUrl).apply(oauth.oauth2Configuration()).build();
	}
}
