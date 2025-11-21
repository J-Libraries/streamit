package in.app.streamit.user.history.repo;

import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.user.history.model.WatchHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WatchHistoryRepository extends JpaRepository<WatchHistoryEntity, Long> {

    List<WatchHistoryEntity> findByUserOrderByWatchedAtDesc(UserEntity user);
}
