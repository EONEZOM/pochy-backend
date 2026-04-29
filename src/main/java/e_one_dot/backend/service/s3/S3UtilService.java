package e_one_dot.backend.service.s3;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3UtilService {

    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_EXTENSIONS = List.of("jpg", "jpeg", "png", "webp", "avif", "gif", "svg");  //가능한 파일 확장자
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif",
            "image/svg+xml",
            "image/avif"
    );

    private final S3Client s3Client;
    @Value("${aws.s3.bucket-name}")
    private String bucket;

    /**
     * 파일 업로드
     */
    public String upload(MultipartFile file, String directory) {

        validateFile(file);  //파일 확장자 및 크기 검사

        try {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                throw new BusinessBaseException(ErrorCode.BAD_REQUEST);
            }
            String extension = extractExtension(originalFilename);

            String key = directory + "/" + UUID.randomUUID() + "." + extension;

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();

            //s3에 업로드
            s3Client.putObject(
                    putObjectRequest,
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );
            return key;
        } catch (IOException e) {
            throw new BusinessBaseException(ErrorCode.S3_SERVER_ERROR);
        }
    }

    /**
     * 확장자 추출
     */
    private String extractExtension(String filename) {
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 파일 확장자 및 크기 검사
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessBaseException(ErrorCode.FILE_NULL);
        }

        // 1. 크기 체크
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessBaseException(ErrorCode.FILE_SIZE_INVALID);
        }

        // 2. 확장자 체크
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessBaseException(ErrorCode.FILE_EXTENSION_NULL);
        }
        String extension = extractExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessBaseException(ErrorCode.FILE_EXTENSION_INVALID);
        }

        //contentType 검사
        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            throw new BusinessBaseException(ErrorCode.FILE_EXTENSION_NULL);
        }
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessBaseException(ErrorCode.FILE_EXTENSION_INVALID);
        }
    }
}
