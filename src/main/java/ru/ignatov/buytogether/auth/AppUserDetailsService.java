package ru.ignatov.buytogether.auth;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.NullUnmarked;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.ignatov.buytogether.user.AppUser;
import ru.ignatov.buytogether.user.UserRepository;

@Service
@NullMarked
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {
        AppUser user = userRepository.findByEmail(email.strip().toLowerCase()).orElseThrow(
                () -> new UsernameNotFoundException("Пользователь с указанным email не найден"));

        return User.builder().username(user.getEmail()).password(user.getPasswordHash()).roles("USER").build();
    }
}
