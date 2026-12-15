package com.example.lolchampionpool.controller;

import com.example.lolchampionpool.auth.AuthenticationService;
import com.example.lolchampionpool.auth.JwtService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationService authenticationService;
    private final JwtService jwtService;

    public AuthController(AuthenticationService authenticationService, JwtService jwtService) {
        this.authenticationService = authenticationService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody RegisterRequest request) {
        try {
            authenticationService.register(request.username(), request.password());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "このユーザー名は登録済みです");
        }
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        if (!authenticationService.authenticate(request.username(), request.password())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "ユーザー名またはパスワードが違います");
        }

        return new LoginResponse(jwtService.generateToken(request.username().trim()));
    }

    @GetMapping("/me")
    public MeResponse me(Principal principal) {
        return new MeResponse(principal.getName());
    }

    public record MeResponse(String username) {}

    public record RegisterRequest(String username, String password) {}

    public record LoginRequest(String username, String password) {}

    public record LoginResponse(String token) {}
}