package in.app.streamit.auth.utils;

import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthUtils {

    private final AuthService authService;

    public UserEntity requireUser(String authHeader){
        String token = extractToken(authHeader);
        return authService.validateToken(token).orElseThrow(() -> new IllegalArgumentException("Invalid User"));
    }
    public String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing or invalid Authorization header");
        }
        return authHeader.substring("Bearer ".length());
    }
}
