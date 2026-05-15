package e_one_dot.backend.service.image;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.ProfileDefaultImage;
import e_one_dot.backend.repository.ProfileDefaultImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ProfileDefaultImageService {
    private final ProfileDefaultImageRepository defaultImageRepository;

    /**
     * 랜덤으로 프로필 기본 이미지 조회
     */
    public String getRandomImage() {
        List<String> images =defaultImageRepository.findAllImageUrls();
        if (images.isEmpty()) {
            throw new BusinessBaseException(ErrorCode.PROFILE_DB_NOT_FOUND);
        }
        //랜덤 뽑기
        int index = ThreadLocalRandom.current().nextInt(images.size());
        return images.get(index);
    }
}
