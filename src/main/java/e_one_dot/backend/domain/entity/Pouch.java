package e_one_dot.backend.domain.entity;

import e_one_dot.backend.dto.pouch.PouchRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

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

    @OneToMany(mappedBy = "pouch", cascade = CascadeType.ALL, orphanRemoval = true)  //파우치 삭제되면 화장품 조합도 같이 삭제
    private List<MyCosmeticsPouch> myCosmeticsPouches = new ArrayList<>();

    @OneToMany(mappedBy = "pouch", cascade = CascadeType.ALL, orphanRemoval = true)  //파우치 삭제되면 와펜 조합도 같이 삭제
    private List<WappenPouch> wappenPouches = new ArrayList<>();

    public void update(PouchRequest.PouchUpdateDto request, String imageUrl) {
        this.name = request.getTheme();
        if (imageUrl != null) {
            this.imageUrl = imageUrl;
        }
    }

    public void updateImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
