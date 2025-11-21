package in.app.streamit.user.watchlist.service;


import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.streams.model.MovieEntity;
import in.app.streamit.streams.service.MovieService;
import in.app.streamit.user.watchlist.model.WatchlistEntity;
import in.app.streamit.user.watchlist.repo.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final MovieService movieService;

    @Transactional
    public void addToWatchlist(UserEntity user, Long movieId){
        watchlistRepository.findByUserIdAndMovieId(user.getId(), movieId)
                .ifPresent(w -> {
                    return;
                });
        MovieEntity movie = movieService.getMovie(movieId);
        WatchlistEntity watchlist = WatchlistEntity.builder()
                .user(user)
                .movie(movie)
                .createdAt(Instant.now())
                .build();
        watchlistRepository.save(watchlist);
    }

    @Transactional
    public void removeFromWatchlist(UserEntity user, Long movieId){
        watchlistRepository.findByUserIdAndMovieId(user.getId(), movieId)
                .ifPresent(watchlistRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<WatchlistEntity> getWatchlist(UserEntity user){
        return watchlistRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
