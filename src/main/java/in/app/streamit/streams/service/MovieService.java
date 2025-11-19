package in.app.streamit.streams.service;


import in.app.streamit.catalog.genres.model.GenreEntity;
import in.app.streamit.catalog.genres.repo.GenreRepository;
import in.app.streamit.streams.model.MovieEntity;
import in.app.streamit.streams.repo.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    @Transactional
    public MovieEntity createMovie(String title, String description,  String storedFileName){
        MovieEntity movieEntity = MovieEntity.builder()
                .title(title)
                .description(description)
                .storedFileName(storedFileName)
                .createdAt(Instant.now())
                .build();
        return movieRepository.save(movieEntity);
    }

    @Transactional(readOnly = true)
    public List<MovieEntity> getAllMovies(){
        return movieRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MovieEntity getMovie(long id){
        return movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found: " + id));
    }

    @Transactional
    public MovieEntity addGenreToMovie(Long movieId, Long genreId){
        MovieEntity movie = getMovie(movieId);
        GenreEntity genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new IllegalArgumentException("Genre Not Found"));
        movie.getGenres().add(genre);
        return movieRepository.save(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieEntity> getMovieByGenreName(String genreName){
        return movieRepository
                .findAll()
                .stream()
                .filter(movie ->
                        movie
                        .getGenres()
                        .stream()
                        .anyMatch(g -> g.getName().equalsIgnoreCase(genreName)))
                .toList();
    }
}
