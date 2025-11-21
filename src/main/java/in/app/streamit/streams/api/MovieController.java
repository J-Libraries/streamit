package in.app.streamit.streams.api;


import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.auth.service.AuthService;
import in.app.streamit.auth.utils.AuthUtils;
import in.app.streamit.storage.StoredVideo;
import in.app.streamit.storage.VideoStorageService;
import in.app.streamit.streams.model.MovieEntity;
import in.app.streamit.streams.model.MovieVideoVariantEntity;
import in.app.streamit.streams.model.dto.CreateMovieRequest;
import in.app.streamit.streams.model.dto.MovieResponse;
import in.app.streamit.streams.service.MovieService;
import in.app.streamit.streams.service.MovieVideoVariantService;
import in.app.streamit.user.history.service.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.*;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Arrays;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin("*")
public class MovieController {

    private final MovieService movieService;
    private final AuthUtils authUtils;
    private final WatchHistoryService watchHistoryService;
    private final VideoStorageService videoStorageService;
    private final MovieVideoVariantService videoVariantService;

    @Value("${streamit.http.base-url}")
    private String httpBaseUrl;

    @Value("${streamit.videos.base-path:videos}")
    private String videosBasePath;


    @PostMapping(consumes = "multipart/form-data")
    public Mono<MovieResponse> uploadMovie(
            @RequestPart("title") String title,
            @RequestPart(value = "description", required = false) String description,
            @RequestPart("file") FilePart filePart
    ) {
        return videoStorageService.storeVideo(filePart)
                .map(storedFileName -> {
                    MovieEntity movie = movieService.createMovie(title, description, storedFileName);
                    return MovieResponse.from(movie, httpBaseUrl);
                });
    }


    @PostMapping
    public MovieResponse createMovie(@RequestBody CreateMovieRequest request) {
        MovieEntity movieEntity = movieService.createMovie(request.getTitle(), request.getDescription(), request.getFilePath());
        return MovieResponse.from(movieEntity, httpBaseUrl);
    }

    @GetMapping
    public List<MovieResponse> listMovies(@RequestParam(name = "genre", required = false) String genreName) {
        List<MovieEntity> movies;
        if (genreName == null || genreName.isBlank()) {
            movies = movieService.getAllMovies();
        } else {
            movies = movieService.getMovieByGenreName(genreName);
        }

        return movies.stream().map(m -> MovieResponse.from(m, httpBaseUrl)).toList();
    }

    @GetMapping("/{id}")
    public MovieResponse getMovie(@PathVariable Long id) {
        MovieEntity movieEntity = movieService.getMovie(id);
        return MovieResponse.from(movieEntity, httpBaseUrl);
    }

    @PostMapping("/{movieId}/genres/{genreId}")
    public Mono<MovieResponse> addGenreToMovie(@PathVariable Long movieId, @PathVariable Long genreId) {
        return Mono.fromCallable(() -> {
            MovieEntity movie = movieService.addGenreToMovie(movieId, genreId);
            return MovieResponse.from(movie, httpBaseUrl);
        });
    }

    @GetMapping(value = "/{id}/stream", produces = "video/mp4")
    public Mono<ResponseEntity<Flux<DataBuffer>>> streamMovie(
            @PathVariable long id,
            @RequestParam(value = "quality", required = false) String quality,
            @RequestHeader(value = "Range", required = false) String rangeHeader,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        return Mono.fromCallable(() -> {
            if (authHeader != null && authHeader.startsWith("Bearer")) {
                try {
                    UserEntity user = authUtils.requireUser(authHeader);
                    try {
                        watchHistoryService.logWatch(user, id, 0L);
                    } catch (Exception e) {
                        log.warn("Failed to log watch history for user {} and movie {}: {}",
                                user.getId(), id, e.getMessage());
                    }
                } catch (Exception e) {
                    log.warn("Ignoring invalid auth header for streaming history: {}", e.getMessage());
                }
            }


            log.info("/movies/{}/stream requested, Range={}", id, rangeHeader);
            MovieEntity movieEntity = movieService.getMovie(id);
            MovieVideoVariantEntity variant = videoVariantService.findBestVariant(id, quality);

            Path baseDir = Paths.get(videosBasePath).toAbsolutePath().normalize();
            Path path = baseDir.resolve(movieEntity.getStoredFileName()).normalize();

            long fileSize = Files.size(path);
            long start = 0;
            long end = fileSize - 1;

            if (rangeHeader != null && rangeHeader.startsWith("bytes")) {
                String rangeValue = rangeHeader.substring("bytes=".length());
                String[] parts = rangeValue.split("-", 2);
                try{
                    if(!parts[0].isBlank()) start = Long.parseLong(parts[0]);
                    if(parts.length > 1 && !parts[1].isBlank()) end = Long.parseLong(parts[1]);
                }catch (NumberFormatException ignored){
                    start = 0;
                    end = fileSize - 1;
                }
                if(start < 0) start = 0;
                if(end > fileSize - 1) end = fileSize - 1;
                if(start > end){
                    start = 0;
                    end = fileSize - 1;
                }
            }
            long contentLength = end - start + 1;

            DefaultDataBufferFactory bufferFactory = new DefaultDataBufferFactory();
            long finalStart = start;
            Flux<DataBuffer> body = Flux.create((FluxSink<DataBuffer> sink) -> {
               FileInputStream fis = null;
               try{
                   fis = new FileInputStream(path.toFile());
                   long toSkip = finalStart;
                   while (toSkip > 0){
                       long skipped = fis.skip(toSkip);
                       if(skipped <= 0) break;
                       toSkip -= skipped;
                   }
                   AtomicLong remaining = new AtomicLong(contentLength);
                   byte[] buffer = new byte[4096];
                   FileInputStream finalFis = fis;
                   sink.onCancel(() -> {
                       try {
                           finalFis.close();
                       } catch (IOException ignored) {}
                   });
                   sink.onDispose(() -> {
                       try {
                           finalFis.close();
                       } catch (IOException ignored) {}
                   });

                   while(remaining.get() > 0){
                       int toRead = (int) Math.min(buffer.length, remaining.get());
                       int r = fis.read(buffer, 0, toRead);
                       if(r == -1) break;
                       byte[] chunk = (r == buffer.length) ? buffer.clone() : Arrays.copyOf(buffer, r);
                       DataBuffer db = bufferFactory.wrap(chunk);
                       sink.next(db);
                       remaining.addAndGet(-r);
                   }
                   sink.complete();
               }catch (IOException e){
                   sink.error(e);
               }finally {
                   try { if (fis != null) fis.close(); } catch (IOException ignored) {}
               }
            }, FluxSink.OverflowStrategy.BUFFER).subscribeOn(Schedulers.boundedElastic());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.valueOf("video/mp4"));
            headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");
            headers.setContentLength(contentLength);

            HttpStatus status = HttpStatus.OK;
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                headers.set(HttpHeaders.CONTENT_RANGE, String.format("bytes %d-%d/%d", start, end, fileSize));
                status = HttpStatus.PARTIAL_CONTENT;
            }

            log.info("Returning response status={} contentLength={} quality={}", status, contentLength, variant.getQuality());

            return ResponseEntity.status(status).headers(headers).body(body);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @PostMapping(value = "/{id}/variants", consumes = "multipart/form-data")
    public Mono<Void> uploadVariant(
            @PathVariable Long id,
            @RequestPart("quality") String quality,
            @RequestPart("file") FilePart filePart,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return Mono.fromRunnable(() -> {
            authUtils.requireUser(authHeader);

        }).then(videoVariantService.uploadVariant(id, quality, filePart).then());
    }
}

