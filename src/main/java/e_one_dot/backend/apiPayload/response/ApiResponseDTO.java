package e_one_dot.backend.apiPayload.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter  //getter가 있어야 private필드를 알 수 있어서 json 직렬화를 할 수 있다.
@AllArgsConstructor
@JsonPropertyOrder({"isSuccess", "code", "message", "result"})  //json property의 순서를 지정
public class ApiResponseDTO<T> {

    private final boolean isSuccess; // 성공 여부
    private String code;
    private String message;
    @JsonInclude(JsonInclude.Include.NON_NULL)  //result가 null이면 응답에서 제외
    private T result;

    //요청 성공 응답
    public static <T> ApiResponseDTO<T> onSuccess(T result) {
        return new ApiResponseDTO<>(true, "COMMON200", "성공", result);
    }

    // 요청 실패 응답
    public static <T> ApiResponseDTO<T> onFailure(T result) {
        return new ApiResponseDTO<>(false, "COMMON400", "실패", result);
    }

    //요청 성공 응답 - 확장
    public static <T> ApiResponseDTO<T> onSuccess(String code, String message, T result) {
        return new ApiResponseDTO<>(true, code, message, result);
    }
}
