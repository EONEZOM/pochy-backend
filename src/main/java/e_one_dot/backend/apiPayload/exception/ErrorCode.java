package e_one_dot.backend.apiPayload.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    /**
     * 400 = BAD_REQUEST
     * 401 = UNAUTHORIZED
     * 403 = FORBIDDEN
     * 404 = NOT_FOUND
     * 405 = METHOD_NOT_ALLOWED
     * code는 위와 같이 코드 번호를 지키고, 뒤에 세부번호를 자유롭게 붙인다. ex) 회원이 존재하지 않을 땐 NOT_FOUND니까 4042
     */
    //일반적인 에러
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON500", "서버 에러, 관리자에게 문의 바랍니다."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "COMMON400", "잘못된 요청입니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "COMMON401", "인증이 필요합니다."),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "COMMON4001", "Validation Error입니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "COMMON403", "금지된 요청입니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON404", "요청한 정보를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "COMMON405", "잘못된 HTTP 메서드를 호출했습니다."),

    //Member 관련
    MEMBER_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "MEMBER4001", "이미 가입된 회원입니다."),
    MEMBER_JWT_TOKEN_EXPIRE(HttpStatus.UNAUTHORIZED, "MEMBER4011", "토큰이 만료되었습니다."),
    MEMBER_JWT_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "MEMBER4012", "유효하지 않은 토큰입니다."),
    MEMBER_JWT_TOKEN_NULL(HttpStatus.UNAUTHORIZED, "MEMBER4013", "토큰이 존재하지 않습니다."),
    MEMBER_REDIS_TOKEN_NOT_FOUND(HttpStatus.NOT_FOUND, "MEMBER4041", "Redis에서 토큰을 찾을 수 없습니다."),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MEMBER4042", "회원이 존재하지 않습니다."),
    MEMBER_WITHDRAW(HttpStatus.BAD_REQUEST, "MEMBER400-4", "탈퇴한 회원의 이메일입니다. 다른 이메일을 사용해주세요."),
    MEMBER_NICKNAME_EXISTS(HttpStatus.BAD_REQUEST, "MEMBER400-2", "이미 존재하는 닉네임입니다."),
    MEMBER_EMAIL_EXISTS(HttpStatus.BAD_REQUEST, "MEMBER400-3", "이미 존재하는 이메일입니다."),

    //S3 관련
    S3_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "S3500", "S3 서버 에러"),
    S3_INVALID_FILE(HttpStatus.BAD_REQUEST, "S34001", "잘못된 이미지 파일입니다."),
    S3_DELETE_FAILED(HttpStatus.BAD_REQUEST, "S3400-2", "S3 삭제 실패"),

    //이미지 파일 관련
    FILE_NULL(HttpStatus.BAD_REQUEST, "FILE4001", "이미지 파일이 없습니다."),
    FILE_SIZE_INVALID(HttpStatus.BAD_REQUEST, "FILE4002", "이미지 파일 용량이 큽니다."),
    FILE_EXTENSION_INVALID(HttpStatus.BAD_REQUEST, "FILE4003", "허용되지 않은 파일 확장자입니다."),
    FILE_EXTENSION_NULL(HttpStatus.BAD_REQUEST, "FILE4004", "파일 확장자가 없습니다."),

    //WishCosmetics
    WISH_NOT_FOUND(HttpStatus.NOT_FOUND, "WISH404", "위시 화장품이 존재하지 않습니다."),
    WISH_DIRECT_IMAGE_INVALID(HttpStatus.BAD_REQUEST, "WISH400-1", "directImages가 존재하지 않거나 Index 범위가 올바르지 않습니다."),
    WISH_CAPTURE_IMAGE_INVALID(HttpStatus.BAD_REQUEST, "WISH400-2", "Capture Image Index 범위가 올바르지 않습니다."),

    //MyCosmetics
    MY_COSMETIC_NOT_FOUND(HttpStatus.NOT_FOUND, "MY404", "내 화장품이 존재하지 않습니다."),
    MY_COSMETIC_OWNER_INVALID(HttpStatus.BAD_REQUEST, "MY400", "내 화장품이 아닙니다."),

    //oauth 소셜 로그인 관련
    OAUTH_INVALID_STATE_CODE(HttpStatus.BAD_REQUEST, "OAUTH4001", "state 코드가 유효하지 않습니다."),
    OAUTH_NAVER_API_FAIL(HttpStatus.INTERNAL_SERVER_ERROR, "OAUTH5001", "네이버 로그인 서버 에러"),
    FEIGN_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "FEIGN500", "외부 API 서버 에러"),

    //Pouch
    POUCH_NOT_FOUND(HttpStatus.NOT_FOUND, "POUCH4041", "파우치가 존재하지 않습니다."),
    POUCH_IS_PRIVATE(HttpStatus.BAD_REQUEST, "POUCH4001", "비공개 파우치입니다."),
    POUCH_OWNER_INVALID(HttpStatus.UNAUTHORIZED, "POUCH4011", "다른 사람의 파우치입니다."),
    INVALID_POUCH_ITEM_REQUEST(HttpStatus.BAD_REQUEST, "POUCH400", "잘못된 아이템 요청입니다."),

    //Wappen
    WAPPEN_NOT_FOUND(HttpStatus.NOT_FOUND, "WAPEN4011", "와펜이 존재하지 않습니다."),

    //FavoritePouch
    FAVORITE_ALREADY_EXIST(HttpStatus.BAD_REQUEST, "FAVORITE400-1", "이미 즐겨찾기를 눌렀습니다."),
    FAVORITE_ALREADY_REMOVED(HttpStatus.BAD_REQUEST, "FAVORITE400-2", "이미 즐겨찾기를 해제했습니다."),

    //EmoticonPouch
    EMOTICON_ALREADY_EXIST(HttpStatus.BAD_REQUEST, "EMOTICON400-1", "이미 해당 이모티콘을 눌렀습니다."),

    //프로필 기본 이미지
    PROFILE_NOT_FOUND(HttpStatus.NOT_FOUND, "PROFILE404-1", "프로필 기본 이미지 조회 실패"),
    PROFILE_DB_NOT_FOUND(HttpStatus.NOT_FOUND, "PROFILE404-2", "프로필 기본 이미지가 DB에 없음(서버 관리자에게 문의)"),



    ;


    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
