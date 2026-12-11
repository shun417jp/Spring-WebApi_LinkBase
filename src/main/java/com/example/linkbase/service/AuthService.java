package com.example.linkbase.service;

import com.example.linkbase.JWT.JwtUtill;
import com.example.linkbase.dto.LoginRequest;
import com.example.linkbase.dto.LoginResponse;
import com.example.linkbase.dto.RegisterRequest;
import com.example.linkbase.dto.UserResponse;
import com.example.linkbase.repository.UserRepository;
import com.example.linkbase.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtill jwtUtill;

    @Transactional
    public UserResponse register(RegisterRequest request) {

        if (userRepository.findByUsername(request.getUsername()) != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "このユーザー名は既に使用されています"
            );
        }

        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "このメールアドレスは既に使用されています"
            );
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "パスワードは72バイト以内で入力してください"
            );
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        try {
            userRepository.insert(user);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "ユーザー名またはメールアドレスが重複しています"
            );
        }

        User createdUser = userRepository.findById(user.getId());

        UserResponse response = new UserResponse();

        response.setId(createdUser.getId());
        response.setUsername(createdUser.getUsername());
        response.setEmail(createdUser.getEmail());
        response.setCreatedAt(createdUser.getCreatedAt());

        return response;
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(
                request.getUsername()
        );

        if (user == null || !passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new BadCredentialsException(
                    "Invalid username or password"
            );
        }

        String token = jwtUtill.generateToken(
                user.getUsername()
        );

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setCreatedAt(user.getCreatedAt());

        return new LoginResponse(
                token,
                "Bearer",
                jwtUtill.getExpiration(),
                response
        );
    }

}