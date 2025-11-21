package in.app.streamit.user.history.api;


import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.service.AuthService;
import in.app.streamit.auth.utils.AuthUtils;
import in.app.streamit.streams.model.dto.MovieResponse;
import in.app.streamit.user.history.model.WatchHistoryEntity;
import in.app.streamit.user.history.service.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/me/history")
@Slf4j
@CrossOrigin("*")
public class WatchHistoryController {

    private final AuthService authService;
    private final WatchHistoryService watchHistoryService;
    private final AuthUtils authUtils;

    @Value("${streamit.http.base-url}")
    private final String baseUrl;

    @GetMapping
    public Mono<List<MovieResponse>> getMyHistory(@RequestHeader(name = "Authorization", required = false) String authHeader){
        return Mono.fromCallable(() -> {
            UserEntity user = authUtils.requireUser(authHeader);
            List<WatchHistoryEntity> history = watchHistoryService.getHistory(user);
            return  history.stream()
                    .map(WatchHistoryEntity::getMovie)
                    .map(movie -> MovieResponse.from(movie, baseUrl))
                    .toList();
        });
    }
}
