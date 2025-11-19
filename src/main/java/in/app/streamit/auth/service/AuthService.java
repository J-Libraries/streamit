package in.app.streamit.auth.service;


import in.app.streamit.auth.model.AuthTokenEntity;
import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.model.dto.AuthResponse;
import in.app.streamit.auth.model.dto.LoginRequest;
import in.app.streamit.auth.model.dto.RegisterRequest;
import in.app.streamit.auth.repo.AuthTokenRepository;
import in.app.streamit.auth.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final AuthTokenRepository authTokenRepository;


    @Transactional
    public AuthResponse register(RegisterRequest request){
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            throw new IllegalArgumentException("User Already Exist");
        });

        String passwordHash = generatePasswordHash(request.getPassword());

        UserEntity user = UserEntity.builder()
                .email(request.getEmail())
                .passwordHash(passwordHash)
                .createdAt(Instant.now())
                .build();
        user = userRepository.save(user);

        AuthTokenEntity token = generateToken(user);

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .token(token.getToken())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request){
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Email or password"));
        String hash = generatePasswordHash(request.getPassword());
        if(!user.getPasswordHash().equals(hash)){
            throw  new IllegalArgumentException("Invalid Email or password");
        }
        AuthTokenEntity token = generateToken(user);
        return AuthResponse.builder()
                .email(user.getEmail())
                .token(token.getToken())
                .userId(user.getId())
                .build();
    }


    private String generatePasswordHash(String password){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private AuthTokenEntity generateToken(UserEntity user){
        String token = UUID.randomUUID().toString();
        AuthTokenEntity tokenEntity = AuthTokenEntity
                .builder()
                .token(token)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();
        return authTokenRepository.save(tokenEntity);
    }



    @Transactional(readOnly = true)
    public Optional<UserEntity> validateToken(String tokenValue){
        return authTokenRepository.findByToken(tokenValue)
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                .map(AuthTokenEntity::getUser);
    }



}
