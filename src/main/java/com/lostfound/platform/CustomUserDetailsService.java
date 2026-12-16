package com.lostfound.platform;

import com.lostfound.platform.entity.User;
import com.lostfound.platform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    System.out.println("=== Login attempt for email: " + email + " ===");
    User user = userRepository.findByEmail(email);
    if (user == null) {
        System.out.println("User NOT found in database.");
        throw new UsernameNotFoundException("User not found");
    }
    System.out.println("User found. Password in DB (hashed): " + user.getPassword());
    System.out.println("Role: " + user.getRole().getName());
    return org.springframework.security.core.userdetails.User
        .withUsername(user.getEmail())
        .password(user.getPassword())
        .roles(user.getRole().getName())
        .build();
}
}