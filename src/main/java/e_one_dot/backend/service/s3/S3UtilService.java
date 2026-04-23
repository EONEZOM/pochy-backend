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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3UtilService {

    private final S3Client s3Client;
    @Value("${aws.s3.bucket-name}")
    private String bucket;

    /**
     * 파일 업로드
     */
    public String upload(MultipartFile file, String directory) {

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
            return getPublicUrl(key);
        } catch (IOException e) {
            throw new BusinessBaseException(ErrorCode.S3_SERVER_ERROR);
        }
    }

    /**
     * URL 생성
     */
    private String getPublicUrl(String key) {
        return "https://" + bucket + ".s3.amazonaws.com/" + key;
    }

    /**
     * 확장자 추출
     */
    private String extractExtension(String filename) {
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
