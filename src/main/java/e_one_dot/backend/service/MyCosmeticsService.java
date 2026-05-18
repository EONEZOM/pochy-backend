package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.MyCosmetics;
import e_one_dot.backend.dto.MyCosmeticsRequestDTO;
import e_one_dot.backend.dto.MyCosmeticsResponseDTO;
import e_one_dot.backend.repository.MyCosmeticsRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import e_one_dot.backend.service.s3.S3UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

// DTO를 엔티티로 변환
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyCosmeticsService {

    private static final String CAPTURE_DIRECTORY = "my_cosmetics_capture";
    private static final String PRODUCT_DIRECTORY = "original/my_product_img"; // 직접 업로드용 폴더

    private final MyCosmeticsRepository myCosmeticsRepository;
    private final S3UtilService s3UtilService;
    private final ImageUrlUtil imageUrlUtil;

    /**
     * [V2] 내 화장품 여러 개 일괄 등록 (네이버 이미지 vs 직접 업로드 이미지 구분)
     */
    @Transactional
    public List<Long> registerListV2(Member member,
                                     List<MultipartFile> captureImages,
                                     List<MultipartFile> directImages,
                                     List<MyCosmeticsRequestDTO.CreateDetailDtoV2> requestList) {

        // 1. 인덱스 유효성 검증 (팀원 로직 이식)
        validationParam(captureImages, directImages, requestList);

        // 2. 캡처 이미지 및 직접 등록 이미지 S3 업로드
        List<String> captureImageUrls = getCaptureImagesUrl(captureImages);
        List<String> directImageUrls = getDirectImageUrls(directImages);

        // 3. 엔티티 변환 (인덱스 매핑 로직 포함)
        List<MyCosmetics> myCosmeticsList = requestList.stream().map(req -> {

            // 이미지 소스 결정: DIRECT 타입이면 업로드된 URL 리스트에서 인덱스로 찾음
            String finalImgUrl = "DIRECT".equals(req.type())
                    ? directImageUrls.get(req.directImageIndex())
                    : req.naverImageUrl();

            return MyCosmetics.builder()
                    .name(req.name())
                    .brand(req.brand())
                    .category(req.category())
                    .subCategory(req.subCategory())
                    .feature(req.feature())
                    .memo(req.memo())
                    .imgUrl(finalImgUrl)
                    .captureUrl(captureImageUrls.get(req.captureImageIndex()))
                    .member(member)
                    .build();
        }).toList();

        return myCosmeticsRepository.saveAll(myCosmeticsList).stream()
                .map(MyCosmetics::getId)
                .toList();
    }

    // 내 화장품 단일 등록
    @Transactional
    public Long registerDirect(Member member, MultipartFile directImage, MultipartFile captureImage, MyCosmeticsRequestDTO.CreateDetailDtoV2 req) {

        // 1. 이미지 업로드
        String directImageUrl = s3UtilService.upload(directImage, PRODUCT_DIRECTORY);
        String captureImageUrl = (captureImage != null) ? s3UtilService.upload(captureImage, CAPTURE_DIRECTORY) : null;

        // 2. 엔티티 생성 및 저장
        MyCosmetics myCosmetic = MyCosmetics.builder()
                .name(req.name())
                .brand(req.brand())
                .category(req.category())
                .subCategory(req.subCategory())
                .feature(req.feature())
                .memo(req.memo())
                .imgUrl(directImageUrl)  // 직접 찍은 사진
                .captureUrl(captureImageUrl)
                .member(member)
                .build();

        return myCosmeticsRepository.save(myCosmetic).getId();
    }

    // --- 헬퍼 메서드 영역 ---

    /**
     * 파라미터 인덱스 유효성 검증
     */
    private void validationParam(List<MultipartFile> captureImages, List<MultipartFile> directImages, List<MyCosmeticsRequestDTO.CreateDetailDtoV2> request) {
        int capSize = (captureImages == null) ? 0 : captureImages.size();
        int dirSize = (directImages == null) ? 0 : directImages.size();

        for (var r : request) {
            if (r.captureImageIndex() < 0 || r.captureImageIndex() >= capSize) {
                throw new BusinessBaseException(ErrorCode.BAD_REQUEST); // 캡처 이미지 인덱스 오류
            }
            if ("DIRECT".equals(r.type())) {
                if (r.directImageIndex() < 0 || r.directImageIndex() >= dirSize) {
                    throw new BusinessBaseException(ErrorCode.BAD_REQUEST); // 직접 등록 이미지 인덱스 오류
                }
            }
        }
    }

    /**
     * S3에 캡처 이미지를 병렬로 업로드 (도련님의 기존 로직 활용)
     */
    private List<String> getCaptureImagesUrl(List<MultipartFile> captureImages) {
        if (captureImages == null || captureImages.isEmpty()) return List.of();
        return IntStream.range(0, captureImages.size())
                .parallel()
                .mapToObj(i -> Map.entry(i, s3UtilService.upload(captureImages.get(i), CAPTURE_DIRECTORY)))
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList();
    }
    private List<String> getDirectImageUrls(List<MultipartFile> directImages) {
        if (directImages == null || directImages.isEmpty()) {
            return List.of();
        }
        return directImages.stream()
                .map(file -> s3UtilService.upload(file, PRODUCT_DIRECTORY))
                .toList();
    }
    @Value("${aws.s3.bucket-name}")
    private String bucket;

    /*
    * 내 화장품 여러 개 일괄 등록
    * */
    @Transactional
    public List<Long> registerList (Member member, List<MultipartFile> captureImages, List<MyCosmeticsRequestDTO> requestList) {

        // 캡처 이미지들을 S3에 병렬로 업로드하고 URL 리스트를 받습니다.
        List<String> captureImageUrls = getCaptureImagesUrl(captureImages);

        // DTO 데이터를 엔티티로 변환
        List<MyCosmetics> myCosmeticsList = IntStream.range(0, requestList.size())
                .mapToObj(i -> {
                    MyCosmeticsRequestDTO dto = requestList.get(i);
                    return MyCosmetics.builder()
                            .name(dto.getName())
                            .brand(dto.getBrand())
                            .category(dto.getCategory())
                            .subCategory(dto.getSubCategory())
                            .feature(dto.getFeature())
                            .memo(dto.getMemo())
                            .imgUrl(dto.getImgUrl()) // 제품 원본 이미지 URL
                            .captureUrl(captureImageUrls.get(i)) // 방금 업로드한 캡처본 URL
                            .member(member)
                            .build();
                })
                .toList();
        // DB에 일괄 저장
        List<MyCosmetics> savedEntities = myCosmeticsRepository.saveAll(myCosmeticsList);

        return savedEntities.stream().map(MyCosmetics::getId).toList();
    }

    /**
     * S3에 이미지를 병렬로 업로드하는 헬퍼 메서드

    private List<String> getCaptureImagesUrl(List<MultipartFile> captureImages) {
        if (captureImages == null || captureImages.isEmpty()) return List.of();

        return IntStream.range(0, captureImages.size())
                .parallel() // 병렬 처리로 속도 향상
                .mapToObj(i -> {
                    MultipartFile file = captureImages.get(i);
                    // "my_cosmetics_capture"는 S3 내의 폴더 경로입니다.
                    return Map.entry(i, s3UtilService.upload(file, "my_cosmetics_capture"));
                })
                .sorted(Map.Entry.comparingByKey()) // 업로드 순서가 뒤섞이지 않게 정렬
                .map(Map.Entry::getValue)
                .toList();
    }
     */


    // 목록 조회(필터)
    public Slice<MyCosmeticsResponseDTO> searchMyCosmetics(Member member, String keyword, String category,
                                                       String subCategory, Long lastId, Integer size, String sort) {

        // Querydsl 리포지토리 호출
        Slice<MyCosmetics> slice = myCosmeticsRepository.search(
                member, keyword, category, subCategory, lastId, size, sort);

        return slice.map(entity -> {
            String productImageUrl = entity.getImgUrl();
            String captureImageUrl = entity.getCaptureUrl();

            if (productImageUrl != null && !productImageUrl.isEmpty() ) {
                productImageUrl = productImageUrl.startsWith("my_product_img/")? imageUrlUtil.getCdnUrl(productImageUrl) : productImageUrl;
            }
            if (captureImageUrl != null && !captureImageUrl.isEmpty() ) {
                captureImageUrl = captureImageUrl.startsWith("my_cosmetics_capture/")? imageUrlUtil.getCdnUrl(captureImageUrl) : captureImageUrl;
            }
                    return MyCosmeticsResponseDTO.builder()
                            .id(entity.getId())
                            .name(entity.getName())
                            .brand(entity.getBrand())
                            .category(entity.getCategory())
                            .subCategory(entity.getSubCategory())
                            .imgUrl(productImageUrl)
                            .captureUrl(captureImageUrl)
                            .createdAt(entity.getCreatedDate())
                            .build();
                }
        );

    }

    public MyCosmeticsResponseDTO getCosmeticDetail(Long id, Member member) {
        // ID와 멤버 정보 모두를 만족하는 엔티티를 찾고 없으면 예외 처리함.
        MyCosmetics entity =
                myCosmeticsRepository.findByIdAndMember(id, member)
                        .orElseThrow(() -> new BusinessBaseException(ErrorCode.NOT_FOUND));

        //url 구분
        String productImageUrl = entity.getImgUrl();
        if (productImageUrl != null && !productImageUrl.isEmpty() ) {
            productImageUrl = productImageUrl.startsWith("my_product_img")? imageUrlUtil.getCdnUrl(productImageUrl) : productImageUrl;
        }

        // 엔티티를 DTO로 변환하여 반환함
        return MyCosmeticsResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .brand(entity.getBrand())
                .category(entity.getCategory())
                .subCategory(entity.getSubCategory())
                /*.price(entity.getPrice())*/
                .feature(entity.getFeature())
                .memo(entity.getMemo())
                .imgUrl(productImageUrl)
                .captureUrl(entity.getCaptureUrl() == null? null : imageUrlUtil.getCdnUrl(entity.getCaptureUrl()))
                .createdAt(entity.getCreatedDate())
                .build();
    }

    /**
    * 내 화장품 수정
    * */
    @Transactional
    public Long updateMyCosmetic(Member member, Long id, MultipartFile directImage, MultipartFile captureImage,
                                 MyCosmeticsRequestDTO.UpdateDto req) {
        // 1. 기존 데이터 조회 및 본인 확인
        MyCosmetics cosmetic = myCosmeticsRepository.findByIdAndMember(id, member)
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.NOT_FOUND));

        // 2. 제품 이미지(imgUrl) 결정 로직
        String finalImgUrl = cosmetic.getImgUrl();

        if (req.naverImageUrl() != null && !req.naverImageUrl().isEmpty()) {
            // [네이버 이미지로 변경 시] 기존 S3 파일이 있었다면 삭제 후 교체
            deleteS3FileIfExist(cosmetic.getImgUrl(), PRODUCT_DIRECTORY);
            finalImgUrl = req.naverImageUrl();
        } else if (req.directImageIndex() != null && directImage != null) {
            // [새로운 직접 업로드 이미지로 변경 시] 기존 S3 파일 삭제 후 새 파일 업로드
            deleteS3FileIfExist(cosmetic.getImgUrl(), PRODUCT_DIRECTORY);
            finalImgUrl = s3UtilService.upload(directImage, PRODUCT_DIRECTORY);
        }

        // 3. 캡처 이미지 처리
        String finalCaptureUrl = cosmetic.getCaptureUrl();

        if (req.captureImageIndex() != null && captureImage != null) {
            // [새로운 캡처 이미지 업로드 시] 기존 파일 삭제 후 업로드
            deleteS3FileIfExist(cosmetic.getCaptureUrl(), CAPTURE_DIRECTORY);
            finalCaptureUrl = s3UtilService.upload(captureImage, CAPTURE_DIRECTORY);
        }

        // 4. 정보 업데이트
        cosmetic.updateMyCosmetics(req, finalImgUrl, finalCaptureUrl);

        return cosmetic.getId();
    }
    /**
     * S3 파일 삭제 헬퍼 (중복 코드 방지)
     */
    private void deleteS3FileIfExist(String url, String directory) {
        if (url != null && url.startsWith(directory)) {
            s3UtilService.delete(url);
        }
    }

    /**
     * 내 화장품 다중 삭제
     */
    @Transactional
    public void deleteMyCosmetics(Member member, MyCosmeticsRequestDTO.DeleteDto request) {
        // 1. 삭제 대상 조회 (S3 파일 삭제를 위해 이미지 경로가 필요하다면 조회해야 함)
        List<MyCosmetics> targets = myCosmeticsRepository.findAllByMemberAndIdIn(member, request.ids());

        if (targets.size() != request.ids().size()) {
            throw new BusinessBaseException(ErrorCode.BAD_REQUEST);
        }

        // 2. S3 파일 삭제 (선택 사항: 용량 관리를 위해 권장)
        targets.forEach(c -> {
            deleteS3FileIfExist(c.getImgUrl(), PRODUCT_DIRECTORY);
            deleteS3FileIfExist(c.getCaptureUrl(), CAPTURE_DIRECTORY);
        });

        // 3. DB 삭제
        myCosmeticsRepository.deleteAllById(request.ids());
    }
}
