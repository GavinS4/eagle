package com.eaglebank.service;

import com.eaglebank.domain.User;
import com.eaglebank.repo.UserRepo;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService implements UserDetailsService {

    private final UserRepo userRepo;
    private final PasswordEncoder encoder;

    public AuthService(UserRepo userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public boolean verifyPassword(User user, String raw){
        return encoder.matches(raw, user.getPasswordHash());
    }

    public String encode(String raw){ return encoder.encode(raw); }

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        User u = userRepo.findById(userId).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new org.springframework.security.core.userdetails.User(
                u.getId(), u.getPasswordHash(), List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
