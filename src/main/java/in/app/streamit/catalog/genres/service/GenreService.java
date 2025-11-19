package in.app.streamit.catalog.genres.service;


import in.app.streamit.catalog.genres.model.GenreEntity;
import in.app.streamit.catalog.genres.repo.GenreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    @Transactional
    public GenreEntity createGenre(String name){
        genreRepository.findByNameIgnoreCase(name).ifPresent(g -> {
            throw new IllegalArgumentException("Genre is already present");
        });
        GenreEntity genre = GenreEntity.builder().name(name).build();
        return genreRepository.save(genre);
    }

    @Transactional(readOnly = true)
    public List<GenreEntity> getAllGenres(){
        return genreRepository.findAll();
    }

    @Transactional
    public GenreEntity getById(Long id){
        return genreRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Genre Not Found : "+id));
    }
}
