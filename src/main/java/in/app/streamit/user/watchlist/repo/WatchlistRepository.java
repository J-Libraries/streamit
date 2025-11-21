package in.app.streamit.user.watchlist.repo;

import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.user.watchlist.model.WatchlistEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<WatchlistEntity, Long> {

    List<WatchlistEntity> findByUserOrderByCreatedAtDesc(UserEntity user);

    Optional<WatchlistEntity> findByUserIdAndMovieId(Long userId, Long movieId);
}
