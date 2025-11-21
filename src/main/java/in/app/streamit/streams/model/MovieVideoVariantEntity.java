package in.app.streamit.streams.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "movie_video_variants",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"movie_id", "quality"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieVideoVariantEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String quality;

    @Column(name = "stored_file_name", nullable = false)
    private String storedFileName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id")
    private MovieEntity movie;

    @Column(nullable = false)
    private Instant createdAt;
}
