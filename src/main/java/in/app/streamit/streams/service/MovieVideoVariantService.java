package in.app.streamit.streams.service;

import in.app.streamit.streams.model.MovieEntity;
import in.app.streamit.streams.model.MovieVideoVariantEntity;
import in.app.streamit.streams.repo.MovieVideoVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovieVideoVariantService {
    private final MovieVideoVariantRepository variantRepository;
    private final MovieService movieService;

    @Value("${streamit.videos.base-path:videos}")
    private String videosBasePath;

    private static final List<String> QUALITY_ORDER = List.of(
            "8k", "4k", "2k", "1080p", "720p", "480p", "360p", "240p", "144p"
    );

    @Transactional
    public Mono<MovieVideoVariantEntity> uploadVariant(Long movieId, String quality, FilePart filePart){
        return Mono.fromCallable(() -> {
            MovieEntity movie = movieService.getMovie(movieId);
            Path baseDir = Paths.get(videosBasePath).toAbsolutePath().normalize();
            if(Files.notExists(baseDir)){
                Files.createDirectories(baseDir);
            }
            String originalFileName = filePart.filename();
            String ext = "";
            int idx = originalFileName.lastIndexOf(".");
            if(idx != -1){
                ext = originalFileName.substring(idx);
            }
            String storedFileName = UUID.randomUUID()+"_"+quality.toLowerCase()+ext;
            Path destination = baseDir.resolve(storedFileName);
            return new Object[]{destination, storedFileName, movie};
        })
                .flatMap(obj -> {
                    MovieEntity movie = (MovieEntity) obj[0];
                    String storedFileName = (String) obj[1];
                    Path destination = (Path) obj[2];
                    return filePart.transferTo(destination)
                            .then(Mono.fromCallable(() -> {
                                MovieVideoVariantEntity variant = variantRepository.findByVideoIdAndQualityIgnoreCase(movie.getId(), quality)
                                        .orElseGet(() -> MovieVideoVariantEntity.builder()
                                                .movie(movie)
                                                .quality(quality.toLowerCase())
                                                .createdAt(Instant.now())
                                                .build());

                                variant.setStoredFileName(storedFileName);
                                return variantRepository.save(variant);
                            }));

                });
    }

    @Transactional(readOnly = true)
    public MovieVideoVariantEntity findBestVariant(Long movieId, String requestedQuality){
        List<MovieVideoVariantEntity> variants = variantRepository.findByMovieId(movieId);
        if(variants.isEmpty()){
            throw new IllegalArgumentException("No variants found for movie: "+movieId);
        }
        String req = requestedQuality == null ? null : requestedQuality.toLowerCase();
        if(req != null){
            return variants.stream()
                    .filter(v -> v.getQuality().equalsIgnoreCase(req))
                    .findFirst()
                    .orElseGet(() -> pickHeighestQuality(variants));
        }
        else{
            return pickHeighestQuality(variants);
        }
    }
    private MovieVideoVariantEntity pickHeighestQuality(List<MovieVideoVariantEntity> variants){
        return variants.stream()
                .min(Comparator.comparingInt(v ->
                        QUALITY_ORDER
                                .indexOf(QUALITY_ORDER.contains(v.getQuality().toLowerCase()) ? v.getQuality().toLowerCase() : "480p")))
                .orElseThrow();
    }
}
