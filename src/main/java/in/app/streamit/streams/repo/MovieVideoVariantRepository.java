package in.app.streamit.streams.repo;

import in.app.streamit.streams.model.MovieVideoVariantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovieVideoVariantRepository extends JpaRepository<MovieVideoVariantEntity, Long> {

    Optional<MovieVideoVariantEntity> findByVideoIdAndQualityIgnoreCase(Long movieId, String quality);

    List<MovieVideoVariantEntity> findByMovieId(Long movieId);
}
