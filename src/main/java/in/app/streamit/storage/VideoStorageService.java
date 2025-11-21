package in.app.streamit.storage;

import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public interface VideoStorageService {
    Mono<String> storeVideo(FilePart filePart);

    Mono<StoredVideo> loadVideo(String storedFileName);


}
