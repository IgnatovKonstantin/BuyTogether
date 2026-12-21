package ru.ignatov.buytogether.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ignatov.buytogether.auth.dto.RegisterRequest;
import ru.ignatov.buytogether.user.AppUser;
import ru.ignatov.buytogether.user.UserRepository;
import ru.ignatov.buytogether.user.dto.UserResponse;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().strip().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с указанной почтой уже существует");
        }

        String hash = passwordEncoder.encode(request.password());
        AppUser user = new AppUser(email, hash, request.displayName().strip());

        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse getCurrentUser(String email) {
        AppUser user = userRepository.findByEmail(email).orElseThrow(
                () -> new IllegalArgumentException("Пользователь с данным email не найден"));

        return UserResponse.from(user);
    }

}
