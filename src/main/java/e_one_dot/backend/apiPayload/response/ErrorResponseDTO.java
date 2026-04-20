package e_one_dot.backend.apiPayload.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter  //getter가 있어야 private필드를 알 수 있어서 json 직렬화를 할 수 있다.
@AllArgsConstructor
@JsonPropertyOrder({"code", "message", "timestamp", "path", "validationErrors"})  //json property의 순서를 지정
public class ErrorResponseDTO {

    private String code;
    private String message;
    private String timestamp;
    private String path;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<ValidationErrorDetailDTO> validationErrors;  //유효성 검증 에러 상세 정보

    public static ErrorResponseDTO of(String code, String message, String timestamp, String path, List<ValidationErrorDetailDTO> errors) {
        return new ErrorResponseDTO(code, message, timestamp, path, errors);
    }
}
