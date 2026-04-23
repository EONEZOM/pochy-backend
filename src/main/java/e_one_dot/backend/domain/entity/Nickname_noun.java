package e_one_dot.backend.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Nickname_noun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long nickname_noun_id;

    private String word;
}
