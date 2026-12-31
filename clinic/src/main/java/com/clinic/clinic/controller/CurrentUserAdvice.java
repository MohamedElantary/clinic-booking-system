package com.clinic.clinic.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.clinic.clinic.controller")
public class CurrentUserAdvice {

    @ModelAttribute("currentEmail")
    public String currentEmail(Authentication authentication) {
        return isLoggedIn(authentication) ? authentication.getName() : null;
    }

    @ModelAttribute("currentRole")
    public String currentRole(Authentication authentication) {
        if (!isLoggedIn(authentication)) {
            return null;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse(null);
    }

    private boolean isLoggedIn(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}