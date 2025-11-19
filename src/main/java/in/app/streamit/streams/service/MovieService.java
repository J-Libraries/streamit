package in.app.streamit.streams.service;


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

    @Autowired
    private final MovieRepository movieRepository;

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
}
