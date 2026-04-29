package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.WishCosmetics;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsRequest;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsResponse;
import e_one_dot.backend.repository.WishCosmeticsRepository;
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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WishCosmeticsService {
    //s3 버킷 폴더
    private static final String CAPTURE_DIRECTORY = "capture_img";
    private static final String PRODUCT_DIRECTORY = "product_img";

    private final S3UtilService s3UtilService;
    private final WishCosmeticsTxService wishCosmeticsTxService;
    private final WishCosmeticsRepository wishCosmeticsRepository;

    @Value("${aws.s3.bucket-name}")
    private String bucket;

    /**
     * 위시 화장품 (여러 개) 저장
     */
    public List<WishCosmeticsResponse.CreateDetailDto> createWishCosmetics(Member member, List<MultipartFile> captureImages, List<WishCosmeticsRequest.CreateDetailDto> request) {

        //이미지 업로드, url 반환
        List<String> captureImagesUrls = getCaptureImagesUrl(captureImages, CAPTURE_DIRECTORY);

        //여러 요청을 각 각 WishCosmetics타입으로 변환해서 리스트로 만들기
        List<WishCosmetics> wishCosmeticsList =
                IntStream.range(0, request.size())
                        .mapToObj(i -> {
                            var wish = request.get(i);

                            return WishCosmetics.builder()
                                    .name(wish.getName())
                                    .brand(wish.getBrand())
                                    .memo(wish.getMemo())
                                    .category(wish.getCategory())
                                    .subCategory(wish.getSubCategory())
                                    .feature(wish.getFeature())
                                    .price(wish.getPrice())
                                    .member(member)
                                    .imgUrl(wish.getProductImageUrl())
                                    .captureUrl(captureImagesUrls.get(i))
                                    .build();
                        })
                        .toList();

        //DB에 wishCosmetics 리스트를 모두 저장 -> 트랜잭션 분리
        return wishCosmeticsTxService.saveWishCosmeticsList(wishCosmeticsList).stream()
                .map(wishCosmetics -> WishCosmeticsResponse.CreateDetailDto.builder()
                .wishCosmeticsId(wishCosmetics.getId())
                .build()).toList();
    }

    /**
     * 위시 화장품 (여러 개) 저장 V2
     */
    public List<WishCosmeticsResponse.CreateDetailDto> createWishCosmeticsV2(Member member, List<MultipartFile> captureImages, List<WishCosmeticsRequest.CreateDetailDtoV2> request) {

        //이미지 업로드, url 반환
        List<String> captureImagesUrls = getCaptureImagesUrl(captureImages, CAPTURE_DIRECTORY);

        //여러 요청을 각 각 WishCosmetics타입으로 변환해서 리스트로 만들기
        List<WishCosmetics> wishCosmeticsList =
                IntStream.range(0, request.size())
                        .mapToObj(i -> {
                            var wish = request.get(i);

                            return WishCosmetics.builder()
                                    .name(wish.getName())
                                    .brand(wish.getBrand())
                                    .memo(wish.getMemo())
                                    .category(wish.getCategory())
                                    .subCategory(wish.getSubCategory())
                                    .feature(wish.getFeature())
                                    .price(wish.getPrice())
                                    .member(member)
                                    .imgUrl(wish.getProductImageUrl())
                                    .captureUrl(captureImagesUrls.get(i))
                                    .build();
                        })
                        .toList();

        //DB에 wishCosmetics 리스트를 모두 저장 -> 트랜잭션 분리
        return wishCosmeticsTxService.saveWishCosmeticsList(wishCosmeticsList).stream()
                .map(wishCosmetics -> WishCosmeticsResponse.CreateDetailDto.builder()
                        .wishCosmeticsId(wishCosmetics.getId())
                        .build()).toList();
    }

    /**
     * 위시 화장품 직접 등록(1장만 등록)
     */
    public WishCosmeticsResponse.CreateDetailDto createWishCosmeticsDirect(Member member, MultipartFile file, WishCosmeticsRequest.CreateDetailDirectDto request) {

        String imageUrl = request.getNaverImageUrl();
        //이미지 업로드, url 반환
        if (file != null && !file.isEmpty()) {
            imageUrl = s3UtilService.upload(file, PRODUCT_DIRECTORY);
        }

        //DB에 wishCosmetics 리스트를 모두 저장 -> 트랜잭션 분리
        WishCosmetics wishCosmetics = wishCosmeticsTxService.saveWishCosmetics(WishCosmetics.builder()
                .name(request.getName())
                .brand(request.getBrand())
                .memo(request.getMemo())
                .category(request.getCategory())
                .subCategory(request.getSubCategory())
                .feature(request.getFeature())
                .price(request.getPrice())
                .member(member)
                .imgUrl(imageUrl)  //네이버 or 직접 등록
                .captureUrl(null)  //직접 등록은 캡처 사진x
                .build());
        return WishCosmeticsResponse.CreateDetailDto.builder()
                .wishCosmeticsId(wishCosmetics.getId())
                .build();
    }

    /**
     * 위시 화장품 목록 조회
     */
    public Slice<WishCosmeticsResponse.ReadListDto> readList(Member member, String keyword, String category, String subCategory, Integer minPrice, Integer maxPrice, Long lastId, Integer size, String sort) {
        Slice<WishCosmetics> slice = wishCosmeticsRepository.search(member, keyword, category, subCategory, minPrice, maxPrice, lastId, size, sort);

        return slice.map(wishCosmetics -> {
            String productImageUrl = wishCosmetics.getImgUrl();
            if (productImageUrl != null && !productImageUrl.isEmpty() ) {
                productImageUrl = productImageUrl.startsWith("product_img/")? getPublicUrl(productImageUrl) : productImageUrl;
            }
            return WishCosmeticsResponse.ReadListDto.builder()
                    .wishCosmeticsId(wishCosmetics.getId())
                    .brand(wishCosmetics.getBrand())
                    .productName(wishCosmetics.getName())
                    .category(wishCosmetics.getCategory())
                    .subCategory(wishCosmetics.getSubCategory())
                    .productImageUrl(productImageUrl)
                    .build();
            }
        );
    }

    /**
     * 위시 화장품 상세 조회
     */
    public WishCosmeticsResponse.ReadDetailDto readDetail(Member member, Long wishCosmeticsId) {
        WishCosmetics wishCosmetics = wishCosmeticsRepository
                .findByIdAndMember(wishCosmeticsId, member)  //보안상 멤버도 꼭 같이 확인!
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.WISH_COSMETICS_NOT_FOUND));

        String productImageUrl = wishCosmetics.getImgUrl();
        if (productImageUrl != null && !productImageUrl.isEmpty() ) {
            productImageUrl = productImageUrl.startsWith("product_img/")? getPublicUrl(productImageUrl) : productImageUrl;
        }

        return WishCosmeticsResponse.ReadDetailDto.builder()
                .wishCosmeticsId(wishCosmetics.getId())
                .productName(wishCosmetics.getName())
                .brand(wishCosmetics.getBrand())
                .category(wishCosmetics.getCategory())
                .subCategory(wishCosmetics.getSubCategory())
                .price(wishCosmetics.getPrice())
                .feature(wishCosmetics.getFeature())
                .memo(wishCosmetics.getMemo())
                .captureImageUrl(wishCosmetics.getCaptureUrl() == null? null : getPublicUrl(wishCosmetics.getCaptureUrl()))
                .productImageUrl(productImageUrl)
                .build();
    }

    /**
     * URL 생성 -> 조회할 때 필요(나중에 CDN 도입할 때 도메인 변경)
     */
    private String getPublicUrl(String key) {
        return key == null? null : "https://" + bucket + ".s3.amazonaws.com/" + key;
    }

    //S3에 캡처 이미지 병렬 업로드
    private List<String> getCaptureImagesUrl(List<MultipartFile> captureImages, String directory) {
        return IntStream.range(0, captureImages.size())
                .parallel()
                .mapToObj(i -> {
                    MultipartFile file = captureImages.get(i);
                    return Map.entry(i, s3UtilService.upload(file, directory));
                })
                .sorted(Map.Entry.comparingByKey()) // 인덱스 기준 정렬
                .map(Map.Entry::getValue)
                .toList();
    }
}
