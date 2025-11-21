package in.app.streamit.user.history.model;

import in.app.streamit.auth.model.UserEntity;
import in.app.streamit.streams.model.MovieEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "watch_history")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WatchHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id")
    private MovieEntity movie;

    @Column(nullable = false)
    private Instant watchedAt;

    @Column
    private Long lastPositonSeconds;


}
