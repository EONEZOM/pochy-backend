package e_one_dot.backend.dto.feed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindFavoriteDto {
    private Long pouchId;
    private String userName;
    private String pouchName;
    private String pouchImageUrl;
}
