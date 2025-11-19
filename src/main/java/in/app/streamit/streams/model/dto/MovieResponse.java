package in.app.streamit.streams.model.dto;

import in.app.streamit.streams.model.MovieEntity;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class MovieResponse {
    private long id;
    private String title;
    private String description;
    private Instant createdAt;
    private String streamingUrl;

    public static MovieResponse from(MovieEntity movieEntity, String baseUrl){
        return MovieResponse.builder()
                .id(movieEntity.getId())
                .title(movieEntity.getTitle())
                .description(movieEntity.getDescription())
                .createdAt(movieEntity.getCreatedAt())
                .streamingUrl(baseUrl + "/api/v1/movies/" + movieEntity.getId() + "/stream")
                .build();
    }
}
