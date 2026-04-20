package e_one_dot.backend.apiPayload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ValidationErrorDetailDTO {  //요청의 Validation 에러의 상세 필드 정보를 보여주기 위한 DTO
    private String field;
    private String message;
}
