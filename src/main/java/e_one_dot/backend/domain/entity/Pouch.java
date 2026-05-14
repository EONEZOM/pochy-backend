package e_one_dot.backend.domain.entity;

import e_one_dot.backend.dto.pouch.PouchRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pouch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pouch_id")
    private Long id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String content;

    private boolean visibility;

    @Column(columnDefinition = "TEXT")
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feed_pouch_id")
    private FeedPouch feedPouch;

    public void update(PouchRequest.UpdateDto request, String imageUrl) {
        this.name = request.getTheme();
        this.imageUrl = imageUrl;
    }
}
