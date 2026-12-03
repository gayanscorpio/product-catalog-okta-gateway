package com.shop.gateway.contoller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

	private static final Logger log = LoggerFactory.getLogger(MeController.class); 

	@GetMapping("/api/me")
	public Map<String, Object> me(@AuthenticationPrincipal OidcUser user) {

		// INFO: one short line per call, with only the user id (the token's "sub")
		log.info("GET /api/me called by sub={}", user.getSubject());

		// DEBUG: details for development. Claim NAMES only, never the token itself
		log.debug("ID token claim names={}", user.getClaims().keySet());
		log.debug("fullName={}, preferredUsername={}, email={}", user.getFullName(), user.getPreferredUsername(),
				user.getEmail());
		log.debug("authorities={}", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());

		String name = Optional.ofNullable(user.getFullName()).or(() -> Optional.ofNullable(user.getPreferredUsername()))
				.orElse(user.getSubject());

		List<String> groups = Optional.ofNullable(user.getClaimAsStringList("groups")).orElse(List.of());
		if (groups.isEmpty()) {
			// the most common setup mistake, so make it visible
			log.warn(
					"No 'groups' claim for sub={}. Check tokenCustomizer() in the auth server (or the groups claim in Okta)",
					user.getSubject());
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("name", name);
		out.put("email", user.getEmail());
		out.put("groups", groups);

		log.info("Returning to React: name={}, groups={}", name, groups); // exactly what the UI will show
		return out;
	}
}