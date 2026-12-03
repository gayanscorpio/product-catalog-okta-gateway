package com.auth.service;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

@Configuration
public class AuthServerConfig {

	/**
	 * ISSUER is the identity of this server and appears as is in every token.
	 * AUDIENCE (api://default) is the API the access tokens are for
	 */
	static final String ISSUER = "http://localhost:9000";
	static final String AUDIENCE = "api://default";

	/**
	 * Security rules for the protocol endpoints only: /oauth2/authorize,
	 * /oauth2/token, /oauth2/jwks, discovery, /userinfo. If an unauthenticated
	 * browser arrives at /oauth2/authorize, it is redirected to /login. .oidc(...)
	 * turns on OpenID Connect (ID tokens, discovery, logout). The
	 * oauth2ResourceServer line protects /userinfo with a bearer token
	 * 
	 * OAuth2 / OIDC endpoints: /oauth2/authorize, /oauth2/token, /oauth2/jwks,
	 * /userinfo, discovery... Gateway: login redirect, token exchange, userinfo,
	 * logout
	 */
	@Bean
	@Order(1)
	SecurityFilterChain authorizationServerChain(HttpSecurity http) throws Exception {
		var as = OAuth2AuthorizationServerConfigurer.authorizationServer();
		http.securityMatcher(as.getEndpointsMatcher()).with(as, c -> c.oidc(Customizer.withDefaults()))
				.authorizeHttpRequests(a -> a.anyRequest().authenticated())
				.exceptionHandling(
						e -> e.defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
								new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
				.oauth2ResourceServer(r -> r.jwt(Customizer.withDefaults())); // protects /userinfo
		return http.build();
	}

	/**
	 * Everything else: the login form. After a successful login, the user continues
	 * to the original /oauth2/authorize request
	 * 
	 * @param http
	 * @return
	 * @throws Exception
	 */
	@Bean
	@Order(2)
	SecurityFilterChain loginChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(a -> a.anyRequest().authenticated()).formLogin(Customizer.withDefaults());
		return http.build();
	}

	/**
	 * Three in-memory demo users. roles("CUSTOMER","VIP") become authorities
	 * ROLE_CUSTOMER and ROLE_VIP
	 */
	@Bean
	UserDetailsService users() {
		return new InMemoryUserDetailsManager(
				User.withUsername("asha").password("{noop}password").roles("CUSTOMER", "VIP").build(),
				User.withUsername("ben").password("{noop}password").roles("CUSTOMER").build(),
				User.withUsername("admin").password("{noop}password").roles("ADMIN").build());
	}

	/**
	 * The gateway's registration. Confidential (has a secret), Authorization Code
	 * plus refresh token. The redirectUri values must exactly match what the
	 * gateway sends ({baseUrl}/login/oauth2/code/idp), and postLogoutRedirectUri
	 * allows the redirect after logout. The scopes list is what the gateway may
	 * request. Access tokens last 10 minutes
	 * 
	 * @return
	 */
	@Bean
	RegisteredClientRepository clients() {
		// The gateway: confidential web client, Authorization Code + refresh token
		RegisteredClient gateway = RegisteredClient.withId(UUID.randomUUID().toString()).clientId("shop-gateway")
				.clientSecret("{noop}gateway-secret")
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
				.redirectUri("http://localhost:5173/login/oauth2/code/idp") // via the Vite proxy
				.redirectUri("http://localhost:8080/login/oauth2/code/idp") // direct to the gateway
				.postLogoutRedirectUri("http://localhost:5173/").postLogoutRedirectUri("http://localhost:8080/")
				.scopes(s -> s.addAll(List.of(OidcScopes.OPENID, OidcScopes.PROFILE, OidcScopes.EMAIL, "groups",
						"offline_access", "catalog:read", "order:read", "order:write")))
				.clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
				.tokenSettings(TokenSettings.builder().accessTokenTimeToLive(Duration.ofMinutes(10)).build()).build();

		// A machine-to-machine client with Client Credentials only. It calls
		// /oauth2/token with Basic auth and gets a token with catalog:read and
		// catalog:reserve, with no user involved
		RegisteredClient orderService = RegisteredClient.withId(UUID.randomUUID().toString()).clientId("order-service")
				.clientSecret("{noop}order-secret")
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
				.authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS).scope("catalog:read")
				.scope("catalog:reserve").build();

		return new InMemoryRegisteredClientRepository(gateway, orderService);
	}

	/**
	 * Runs every time a token is minted. It reads the user's roles, strips ROLE_,
	 * and puts them in a groups claim in both the access token and the ID token.
	 * For access tokens only, it sets aud to api://default
	 */
	@Bean
	OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer() {
		return ctx -> {
			String type = ctx.getTokenType().getValue();
			boolean access = "access_token".equals(type);
			boolean id = "id_token".equals(type);
			if (!access && !id)
				return;

			List<String> groups = ctx.getPrincipal().getAuthorities().stream().map(GrantedAuthority::getAuthority)
					.filter(a -> a.startsWith("ROLE_")).map(a -> a.substring("ROLE_".length())).toList();
			ctx.getClaims().claim("groups", groups);

			if (access)
				ctx.getClaims().audience(List.of(AUDIENCE));
		};
	}

	/**
	 * Sets the issuer URL published in the discovery document at
	 * /.well-known/openid-configuration
	 * 
	 * @return
	 */
	@Bean
	AuthorizationServerSettings authorizationServerSettings() {
		return AuthorizationServerSettings.builder().issuer(ISSUER).build();
	}

	/**
	 * Generates an RSA key pair at startup. The private key signs tokens, and the
	 * public key is published at /oauth2/jwks
	 */
	@Bean
	JWKSource<SecurityContext> jwkSource() throws Exception {
		KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
		gen.initialize(2048);
		KeyPair kp = gen.generateKeyPair();
		RSAKey rsa = new RSAKey.Builder((RSAPublicKey) kp.getPublic()).privateKey(kp.getPrivate())
				.keyID(UUID.randomUUID().toString()).build();
		return new ImmutableJWKSet<>(new JWKSet(rsa));
	}

	/**
	 * Verifies tokens using the same key
	 * 
	 * @param jwkSource
	 * @return
	 */
	@Bean
	JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
		return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
	}

}
