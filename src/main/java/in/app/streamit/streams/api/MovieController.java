package in.app.streamit.streams.api;


import in.app.streamit.streams.model.MovieEntity;
import in.app.streamit.streams.model.dto.CreateMovieRequest;
import in.app.streamit.streams.model.dto.MovieResponse;
import in.app.streamit.streams.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.*;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin("*")
public class MovieController {

    private final MovieService movieService;

    @Value("${streamit.http.base-url:http://localhost:8080}")
    private String httpBaseUrl;

    @Value("${streamit.videos.base-path:videos}")
    private String videosBasePath;


    @PostMapping(consumes = "multipart/form-data")
    public Mono<MovieResponse> uploadMovie(
            @RequestPart("title") String title,
            @RequestPart(value = "description", required = false) String description,
            @RequestPart("file") FilePart filePart
            ){
        return Mono.fromCallable(() -> {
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
           String storedFileName = UUID.randomUUID()+ext;
           Path destination = baseDir.resolve(storedFileName);

           log.info("Storing uploaded movie '{}' as {}", title, destination);

            return new Object[] { destination, storedFileName };

        }).flatMap(obj -> {
            Path destination = (Path) obj[0];
            String storedFilePath = (String) obj[1];
            return filePart.transferTo(destination)
                    .then(Mono.fromCallable(() -> {
                        MovieEntity movieEntity = movieService.createMovie(title, description, storedFilePath);
                        return MovieResponse.from(movieEntity, httpBaseUrl);
                    }));
        });
    }


    @PostMapping
    public MovieResponse createMovie(@RequestBody CreateMovieRequest request){
        MovieEntity movieEntity = movieService.createMovie(request.getTitle(), request.getDescription(), request.getFilePath());
        return MovieResponse.from(movieEntity, httpBaseUrl);
    }

    @GetMapping
    public List<MovieResponse> listMovies(@RequestParam(name = "genre", required = false) String genreName){
        List<MovieEntity> movies;
        if(genreName == null || genreName.isBlank())
        {
            movies = movieService.getAllMovies();
        }
        else{
            movies = movieService.getMovieByGenreName(genreName);
        }

        return movies.stream().map(m -> MovieResponse.from(m, httpBaseUrl)).toList();
    }

    @GetMapping("/{id}")
    public MovieResponse getMovie(@PathVariable Long id){
        MovieEntity movieEntity = movieService.getMovie(id);
        return MovieResponse.from(movieEntity, httpBaseUrl);
    }

    @PostMapping("/{movieId}/genres/{genreId}")
    public Mono<MovieResponse> addGenreToMovie(@PathVariable Long movieId, @PathVariable Long genreId){
        return Mono.fromCallable(() -> {
            MovieEntity movie = movieService.addGenreToMovie(movieId, genreId);
            return MovieResponse.from(movie, httpBaseUrl);
        });
    }

    @GetMapping("/{id}/stream")
    public Mono<ResponseEntity<ResourceRegion>> streamMovie(@PathVariable long id, @RequestHeader HttpHeaders headers){
        return Mono.fromSupplier(() -> {
            MovieEntity movieEntity = movieService.getMovie(id);
            Path baseDir = Paths.get(videosBasePath).toAbsolutePath().normalize();
            Path path = baseDir.resolve(movieEntity.getStoredFileName()).normalize();
            log.info("Streaming movie {} from path {}", movieEntity.getTitle(), path);
            FileSystemResource resource = new FileSystemResource(path.toFile());
            if(!resource.exists()){
                return ResponseEntity.notFound().build();
            }
            long contentLength;
            try {
                contentLength = resource.contentLength();
            } catch (Exception e) {
                log.error("Failed to get content length for {}", path, e);
                return ResponseEntity.internalServerError().build();
            }

            MediaType mediaType = MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM);
            List<HttpRange> ranges = headers.getRange();
            if(ranges.isEmpty()){
                ResourceRegion region = new ResourceRegion(resource, 0, contentLength);
                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .contentType(mediaType)
                        .contentLength(contentLength)
                        .body(region);
            }
            HttpRange range = ranges.get(0);
            long start = range.getRangeStart(contentLength);
            long end = range.getRangeEnd(contentLength);
            long rangeLength = end-start+1;

            ResourceRegion videoRegion = new ResourceRegion(resource, start, rangeLength);
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .contentType(mediaType)
                    .contentLength(videoRegion.getCount())
                    .body(videoRegion);
        });
    }
}
