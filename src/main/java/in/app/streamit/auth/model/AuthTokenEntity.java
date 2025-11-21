package in.app.streamit.auth.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "auth_tokens")
@Getter
@Setter
@Builder
public class AuthTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String token;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant expiresAt;

}
