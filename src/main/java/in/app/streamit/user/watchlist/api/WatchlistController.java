package in.app.streamit.user.watchlist.api;


import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.service.AuthService;
import in.app.streamit.auth.utils.AuthUtils;
import in.app.streamit.streams.model.dto.MovieResponse;
import in.app.streamit.streams.service.MovieService;
import in.app.streamit.user.watchlist.model.WatchlistEntity;
import in.app.streamit.user.watchlist.service.WatchlistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/me/watchlist")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin("*")
public class WatchlistController {


    private final MovieService movieService;
    private final WatchlistService watchlistService;
    private final AuthUtils authUtils;


    @Value("${streamit.http.base-url}")
    private final String baseUrl;

    @GetMapping
    public Mono<List<MovieResponse>> getMyWatchlist(@RequestHeader(name = "Authorization", required = false) String authHeader){
        return Mono.fromCallable(() -> {
            UserEntity user = authUtils.requireUser(authHeader);
            List<WatchlistEntity> entries = watchlistService.getWatchlist(user);
            return entries.stream().map(e -> MovieResponse.from(e.getMovie(), baseUrl)).toList();
        });
    }

    @PostMapping("/{movieId}/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> addToWatchlist(@RequestHeader(name = "Authorization", required = false) String authHeader, @PathVariable Long movieId){
        return Mono.fromRunnable(() -> {
           UserEntity user = authUtils.requireUser(authHeader);
           watchlistService.addToWatchlist(user, movieId);
        });
    }

    @DeleteMapping("/{movieId}/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteFromWatchlist(@RequestHeader(name = "Authorization", required = false) String authHeader, @PathVariable Long movieId){
        return Mono.fromRunnable(() -> {
           UserEntity user = authUtils.requireUser(authHeader);
           watchlistService.removeFromWatchlist(user, movieId);
        });

    }


}
