package com.civictn.platform.engagement.entity;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.post.entity.Post;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "upvotes",
        uniqueConstraints = @UniqueConstraint(name = "uq_upvotes_post_user", columnNames = {"post_id", "user_id"}),
        indexes = {
                @Index(name = "idx_upvotes_post", columnList = "post_id"),
                @Index(name = "idx_upvotes_user", columnList = "user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Upvote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }
}
