package com.example.lolchampionpool.auth;

import com.example.lolchampionpool.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.lolchampionpool.dto.User;
import java.nio.charset.StandardCharsets;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "ユーザー名とパスワードを入力してください。パスワードは72バイト以内です。");
        }

        userRepository.insertUser(username.trim(), passwordEncoder.encode(password));
    }
    public boolean authenticate(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return false;
        }

        User user = userRepository.findByUsername(username.trim());
        return user != null && passwordEncoder.matches(password, user.getPassword());
    }
}