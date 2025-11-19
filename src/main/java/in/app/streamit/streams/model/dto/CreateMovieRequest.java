package in.app.streamit.streams.model.dto;


import lombok.Data;

@Data
public class CreateMovieRequest {
    private String title;
    private String description;
    private String filePath;

}
