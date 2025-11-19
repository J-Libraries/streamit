package in.app.streamit.config;


import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthFilter implements WebFilter {

    private final AuthService authService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        String method =  exchange.getRequest().getMethod().name();

        if("POST".equalsIgnoreCase(method) && path.equals("/api/v1/movies")){
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            String token;
            try{
                token = extractToken(authHeader);
            }catch (IllegalArgumentException e)
            {
                log.warn("Unauthorized request to {}: {}", path, e.getMessage());
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
            return Mono.fromCallable(() -> authService.validateToken(token))
                    .flatMap(userOpt -> {
                        if(userOpt.isEmpty()){
                            log.warn("Invalid/expired token for path {}", path);
                            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                            return exchange.getResponse().setComplete();
                        }
                        UserEntity user = userOpt.get();
                        exchange.getAttributes().put("authenticatedUser", user);
                        return  chain.filter(exchange);
                    });
        }
        return chain.filter(exchange);
    }

    private String extractToken(String authHeader){
        if(authHeader == null || !authHeader.startsWith("Bearer")){
            throw new IllegalArgumentException("Invalid or Expired Token");
        }
        return authHeader.substring("Bearer ".length());
    }
}
