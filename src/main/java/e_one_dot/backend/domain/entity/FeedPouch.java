package e_one_dot.backend.domain.entity;

import jakarta.persistence.*;

@Entity
public class FeedPouch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feed_pouch_id")
    private Long id;

    private int viewCount;

    private double score;
}
