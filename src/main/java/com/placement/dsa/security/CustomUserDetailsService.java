package com.placement.dsa.security;

import com.placement.dsa.entity.User;
import com.placement.dsa.repository.UserRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        String identifier = usernameOrEmail != null ? usernameOrEmail.trim() : "";

        User user = findByIdentifierSingleQuery(identifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username or email: " + identifier));

        if (!user.isEmailVerified()) {
            throw new DisabledException("Email not verified. Please verify your email before logging in.");
        }

        if (!user.isEnabled()) {
            throw new DisabledException("Account is disabled. Please contact the administrator.");
        }

        Set<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toSet());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                true,
                true,
                true,
                authorities
        );
    }

    private java.util.Optional<User> findByIdentifierSingleQuery(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return java.util.Optional.empty();
        }
        java.util.List<User> candidates = userRepository.findByUsernameOrEmailWithRoles(identifier);
        if (candidates.isEmpty()) {
            return java.util.Optional.empty();
        }
        if (candidates.size() == 1) {
            return java.util.Optional.of(candidates.get(0));
        }
        for (User u : candidates) {
            if (identifier.equals(u.getUsername())) {
                return java.util.Optional.of(u);
            }
        }
        for (User u : candidates) {
            if (identifier.equalsIgnoreCase(u.getUsername())) {
                return java.util.Optional.of(u);
            }
        }
        return java.util.Optional.of(candidates.get(0));
    }
}
