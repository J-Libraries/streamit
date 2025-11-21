package in.app.streamit.storage;


import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;


@Getter
@AllArgsConstructor
public class StoredVideo {
    private final Resource resource;
    private final Long contentLength;
    private final MediaType mediaType;
}
