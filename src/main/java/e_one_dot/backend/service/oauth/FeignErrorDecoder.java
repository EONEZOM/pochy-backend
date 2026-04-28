package e_one_dot.backend.service.oauth;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

/**
 * feign client 예외 처리
 */
@Component
public class FeignErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String s, Response response) {
        if (s.contains("naverUserInfoClient")) {
            return new BusinessBaseException(ErrorCode.OAUTH_NAVER_API_FAIL);
        }
        return new BusinessBaseException(ErrorCode.FEIGN_ERROR);
    }
}
