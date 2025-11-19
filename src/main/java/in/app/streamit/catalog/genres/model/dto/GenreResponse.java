package in.app.streamit.catalog.genres.model.dto;

import in.app.streamit.catalog.genres.model.GenreEntity;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GenreResponse {
    private Long id;
    private String name;

    public static  GenreResponse from(GenreEntity genre){
        return GenreResponse.builder()
                .id(genre.getId())
                .name(genre.getName())
                .build();
    }
}
