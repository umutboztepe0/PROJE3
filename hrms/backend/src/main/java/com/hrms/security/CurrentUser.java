package com.hrms.security;

import com.hrms.entity.Role;
import com.hrms.entity.UserAccount;
import com.hrms.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/** Oturum açmış kullanıcıya servis katmanından erişim sağlar. */
@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserAccount get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Oturum bulunamadı");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Kullanıcı bulunamadı"));
    }

    public boolean hasRole(Role... roles) {
        Role current = get().getRole();
        return Arrays.asList(roles).contains(current);
    }
}
