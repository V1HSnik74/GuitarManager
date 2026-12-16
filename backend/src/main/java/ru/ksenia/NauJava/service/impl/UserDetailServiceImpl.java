package ru.ksenia.NauJava.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.security.CustomUserDetails;

@Component
public class UserDetailServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Autowired
    public UserDetailServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String loginInput) throws UsernameNotFoundException {
        User user = userRepository.findByEmailOrUsername(
                loginInput.trim().toLowerCase(), loginInput.trim()
        ).orElseThrow(() -> new UsernameNotFoundException("пользователь не найден"));
        return new CustomUserDetails(user);
    }
}
