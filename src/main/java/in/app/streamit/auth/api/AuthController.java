package in.app.streamit.auth.api;


import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.model.dto.AuthResponse;
import in.app.streamit.auth.model.dto.LoginRequest;
import in.app.streamit.auth.model.dto.RegisterRequest;
import in.app.streamit.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth/")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin("*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<AuthResponse> register(@RequestBody RegisterRequest request){
        return Mono.fromCallable(() -> authService.register(request));
    }

    @PostMapping("/login")
    public Mono<AuthResponse> login(@RequestBody LoginRequest request){
        return Mono.fromCallable(() -> authService.login(request));
    }

    @GetMapping("/me")
    public Mono<AuthResponse> me(@RequestHeader(required = false, name = "Authorization") String authHeader){
        return Mono.fromCallable(() -> {
            String token = extractToken(authHeader);
            Optional<UserEntity> userOpt = authService.validateToken(token);
            UserEntity user = userOpt.orElseThrow(() -> new IllegalArgumentException("Invalid or Expired Auth Token"));

            return AuthResponse.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .token(token)
                    .build();

        });
    }

    private String extractToken(String authHeader){
        if(authHeader == null || !authHeader.startsWith("Bearer")){
            throw new IllegalArgumentException("Missing or Invalid Authorization Header");
        }
        return  authHeader.substring("Bearer ".length());
    }

}
