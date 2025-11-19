package in.app.streamit.streams.model.dto;

import in.app.streamit.catalog.genres.model.GenreEntity;
import in.app.streamit.streams.model.MovieEntity;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
public class MovieResponse {
    private long id;
    private String title;
    private String description;
    private Instant createdAt;
    private String streamingUrl;
    private Set<String> genres;

    public static MovieResponse from(MovieEntity movieEntity, String baseUrl){
        return MovieResponse.builder()
                .id(movieEntity.getId())
                .title(movieEntity.getTitle())
                .description(movieEntity.getDescription())
                .createdAt(movieEntity.getCreatedAt())
                .streamingUrl(baseUrl + "/api/v1/movies/" + movieEntity.getId() + "/stream")
                .genres(movieEntity.getGenres()
                        .stream()
                        .map(GenreEntity::getName)
                        .collect(Collectors.toSet()))
                .build();
    }
}
