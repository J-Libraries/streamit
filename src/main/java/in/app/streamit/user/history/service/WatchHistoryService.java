package in.app.streamit.user.history.service;

import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.streams.model.MovieEntity;
import in.app.streamit.streams.service.MovieService;
import in.app.streamit.user.history.model.WatchHistoryEntity;
import in.app.streamit.user.history.repo.WatchHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WatchHistoryService {

    private final WatchHistoryRepository watchHistoryRepository;
    private final MovieService movieService;

    @Transactional
    public void logWatch(UserEntity user, Long movieId, Long lastPositionSeconds){
        MovieEntity movie = movieService.getMovie(movieId);
        WatchHistoryEntity watchHistory = WatchHistoryEntity.builder()
                .watchedAt(Instant.now())
                .movie(movie)
                .user(user)
                .lastPositonSeconds(lastPositionSeconds)
                .build();
        watchHistoryRepository.save(watchHistory);
    }

    @Transactional(readOnly = true)
    public List<WatchHistoryEntity> getHistory(UserEntity user){
        return watchHistoryRepository.findByUserOrderByWatchedAtDesc(user);
    }
}
