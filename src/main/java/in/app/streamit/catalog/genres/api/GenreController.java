package in.app.streamit.catalog.genres.api;


import in.app.streamit.catalog.genres.model.GenreEntity;
import in.app.streamit.catalog.genres.model.dto.CreateGenreRequest;
import in.app.streamit.catalog.genres.model.dto.GenreResponse;
import in.app.streamit.catalog.genres.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/genres")
@RequiredArgsConstructor
@CrossOrigin("*")
public class GenreController {
    private final GenreService genreService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<GenreResponse> createGenre(@RequestBody CreateGenreRequest request){
        return Mono.fromCallable(()->{
            GenreEntity entity = genreService.createGenre(request.getName());
            return GenreResponse.from(entity);
        });
    }

    @GetMapping
    public List<GenreResponse> getAllGenres(){
        return genreService.getAllGenres().stream().map(GenreResponse::from).toList();
    }
}
