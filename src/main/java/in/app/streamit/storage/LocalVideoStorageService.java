package in.app.streamit.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@Slf4j
public class LocalVideoStorageService implements VideoStorageService{

    @Value("${streamit.videos.base-path:videos}")
    private String videosBasePath;

    @Override
    public Mono<String> storeVideo(FilePart filePart) {
        return Mono.fromCallable(() -> {
            Path baseDir = Paths.get(videosBasePath).toAbsolutePath().normalize();
            if(Files.notExists(baseDir)) Files.createDirectories(baseDir);

            String originalFileName = filePart.filename();
            String ext = "";
            int idx = originalFileName.lastIndexOf(".");
            if(idx != -1){
                ext = originalFileName.substring(idx);
            }
            String storedFileName = originalFileName+ext;
            Path destination = baseDir.resolve(storedFileName);
            return new Object[]{destination, storedFileName};
        }).flatMap(obj -> {
            Path destination = (Path) obj[0];
            String storedFileName = (String) obj[1];
            return filePart.transferTo(destination).thenReturn(storedFileName);
        });
    }

    @Override
    public Mono<StoredVideo> loadVideo(String storedFileName) {
        return Mono.fromCallable(() -> {
            Path baseDir = Paths.get(videosBasePath).toAbsolutePath().normalize();
            Path path = baseDir.resolve(storedFileName).normalize();
            log.info("Loading video from {}", path);
            FileSystemResource resource = new FileSystemResource(path.toFile());
            if(!resource.exists()) throw new IllegalArgumentException("Video Not Found: "+storedFileName);

            long contentLength = resource.contentLength();
            MediaType mediaType = MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM);
            return new StoredVideo(resource, contentLength, mediaType);
        });
    }
}
