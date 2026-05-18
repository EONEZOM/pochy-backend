package e_one_dot.backend.service;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.apiPayload.response.ApiResponseDTO;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.domain.entity.WishCosmetics;
import e_one_dot.backend.dto.wishCosmetics.Type;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsRequest;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsResponse;
import e_one_dot.backend.repository.WishCosmeticsRepository;
import e_one_dot.backend.service.image.ImageUrlUtil;
import e_one_dot.backend.service.s3.S3UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
//@Transactional(readOnly = true)
public class WishCosmeticsService {
    //s3 버킷 폴더
    private static final String CAPTURE_DIRECTORY = "wish_capture_img";
    private static final String PRODUCT_DIRECTORY = "wish_product_img";
    private static final String ORIGINAL_DIRECTORY = "original";

    private final S3UtilService s3UtilService;
    private final WishCosmeticsTxService wishCosmeticsTxService;
    private final WishCosmeticsRepository wishCosmeticsRepository;
    private final ImageUrlUtil imageUrlUtil;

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
    public List<WishCosmeticsResponse.CreateDetailDto> createWishCosmeticsV2(Member member, List<MultipartFile> captureImages, List<MultipartFile> directImages, List<WishCosmeticsRequest.CreateDetailDtoV2> request) {
        //파라미터 유효성 검증
        validationParam(captureImages, directImages, request);

        //직접 첨부한 사진이 존재한다면 업로드, url 반환
        List<String> directImageUrls = getDirectImageUrls(directImages);

        //캡처 사진 업로드, url 반환
        List<String> captureImageUrls = getCaptureImagesUrl(captureImages, CAPTURE_DIRECTORY);

        List<WishCosmetics> wishCosmeticsList = request.stream().map(req -> {
            //네이버 사진 or 첨부 사진 url 추출
            String imgUrl = getImgUrl(req, directImageUrls);

            return WishCosmetics.builder()
                    .name(req.getName())
                    .brand(req.getBrand())
                    .memo(req.getMemo())
                    .category(req.getCategory())
                    .subCategory(req.getSubCategory())
                    .feature(req.getFeature())
                    .price(req.getPrice())
                    .member(member)
                    .imgUrl(imgUrl)
                    .captureUrl(captureImageUrls.get(req.getCaptureImageIndex()))
                    .build();
        }).toList();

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
            imageUrl = s3UtilService.upload(file, ORIGINAL_DIRECTORY + "/" + PRODUCT_DIRECTORY);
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
    @Transactional(readOnly = true)
    public Slice<WishCosmeticsResponse.ReadListDto> readList(Member member, String keyword, String category, String subCategory, Integer minPrice, Integer maxPrice, Long lastId, Integer size, String sort) {
        Slice<WishCosmetics> slice = wishCosmeticsRepository.search(member, keyword, category, subCategory, minPrice, maxPrice, lastId, size, sort);

        return slice.map(wishCosmetics -> {
            String productImageUrl = wishCosmetics.getImgUrl();
            String captureImageUrl = wishCosmetics.getCaptureUrl();
            if (productImageUrl != null && !productImageUrl.isEmpty() ) {
                productImageUrl = productImageUrl.startsWith("original/")? imageUrlUtil.getThumbnailUrl(productImageUrl) : productImageUrl;
            }
            if (captureImageUrl != null && !captureImageUrl.isEmpty() ) {
                captureImageUrl = captureImageUrl.startsWith("wish_capture_img/")? imageUrlUtil.getCdnUrl(captureImageUrl) : captureImageUrl;
            }
            return WishCosmeticsResponse.ReadListDto.builder()
                    .wishCosmeticsId(wishCosmetics.getId())
                    .brand(wishCosmetics.getBrand())
                    .productName(wishCosmetics.getName())
                    .category(wishCosmetics.getCategory())
                    .subCategory(wishCosmetics.getSubCategory())
                    .productImageUrl(productImageUrl)
                    .captureImageUrl(captureImageUrl)
                    .price(wishCosmetics.getPrice())
                    .build();
            }
        );
    }

    /**
     * 위시 화장품 상세 조회
     */
    @Transactional(readOnly = true)
    public WishCosmeticsResponse.ReadDetailDto readDetail(Member member, Long wishCosmeticsId) {
        WishCosmetics wishCosmetics = wishCosmeticsRepository
                .findByIdAndMember(wishCosmeticsId, member)  //보안상 멤버도 꼭 같이 확인!
                .orElseThrow(() -> new BusinessBaseException(ErrorCode.WISH_NOT_FOUND));

        String productImageUrl = wishCosmetics.getImgUrl();
        if (productImageUrl != null && !productImageUrl.isEmpty() ) {
            productImageUrl = productImageUrl.startsWith("wish_product_img")? imageUrlUtil.getCdnUrl(productImageUrl) : productImageUrl;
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
                .captureImageUrl(wishCosmetics.getCaptureUrl() == null? null : imageUrlUtil.getCdnUrl(wishCosmetics.getCaptureUrl()))
                .productImageUrl(productImageUrl)
                .build();
    }

    /**
     * 위시 화장품 수정
     */
    public WishCosmeticsResponse.UpdateDto updateWishCosmetics(Member member, Long wishCosmeticsId, MultipartFile productDirectImage, MultipartFile captureImage, WishCosmeticsRequest.UpdateDto request) {
        //상품 이미지 업로드, url 반환
        String imageUrl = request.getNaverImageUrl();
        if (productDirectImage != null && !productDirectImage.isEmpty()) {
            imageUrl = s3UtilService.upload(productDirectImage, ORIGINAL_DIRECTORY + "/" + PRODUCT_DIRECTORY);
        }

        //캡처 사진 업로드, url 반환
        String captureUrl = null;
        if (captureImage != null && !captureImage.isEmpty()) {
            captureUrl = s3UtilService.upload(captureImage, CAPTURE_DIRECTORY);
        }

        //수정 트랜잭션
        wishCosmeticsTxService.updateWishCosmetics(member, wishCosmeticsId, request, imageUrl, captureUrl);
        return WishCosmeticsResponse.UpdateDto.builder()
                .wishCosmeticsId(wishCosmeticsId)
                .build();
    }

    /**
     * 위시 화장품 다중 삭제
     */
    @Transactional
    public void deleteWishCosmetics(Member member, WishCosmeticsRequest.DeleteDto request) {
        //벌크 연산이긴 한데 영속화 안돼서 주의해야함
        int deletedCount = wishCosmeticsRepository.deleteByMemberAndIdIn(member, request.getWishCosmeticsIds());
        //삭제된 건수와 요청 id 개수가 다르면 없는 id를 요청한 것이므로 실패
        if (deletedCount != request.getWishCosmeticsIds().size()) {
            throw new BusinessBaseException(ErrorCode.WISH_NOT_FOUND);
        }
    }


    //=============================================================================================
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

    //타입에 맞게 상품 이미지 추출
    private String getImgUrl(WishCosmeticsRequest.CreateDetailDtoV2 req, List<String> directImageUrls) {
        String imgUrl;
        //첨부 사진인 경우
        if (req.getProductImage().getType() == Type.DIRECT) {
            Integer index = req.getProductImage().getDirectImageIndex();
            //DIRECT 타입인데 이미지가 없으면 예외
            if (directImageUrls.isEmpty()) {
                throw new BusinessBaseException(ErrorCode.WISH_DIRECT_IMAGE_INVALID);
            }
            imgUrl = directImageUrls.get(index);
        }
        //네이버 사진인 경우
        else {
            imgUrl = req.getProductImage().getNaverImageUrl();
        }
        return imgUrl;
    }

    //첨부 사진 url 추출
    private List<String> getDirectImageUrls(List<MultipartFile> directImages) {
        List<String> directImageUrls;
        //첨부 사진이 존재하면 s3 업로드 후 url 추출
        if (directImages != null && !directImages.isEmpty()) {
            directImageUrls = directImages.stream().map(img ->
                    s3UtilService.upload(img, ORIGINAL_DIRECTORY + "/" + PRODUCT_DIRECTORY)
            ).toList();
        } else {
            directImageUrls = new ArrayList<>();
        }
        return directImageUrls;
    }

    //파라미터 유효성 검증
    private void validationParam(List<MultipartFile> captureImages, List<MultipartFile> directImages, List<WishCosmeticsRequest.CreateDetailDtoV2> request) {
        int captureSize = (captureImages == null) ? 0 : captureImages.size();
        int directSize = (directImages == null) ? 0 : directImages.size();

        for (WishCosmeticsRequest.CreateDetailDtoV2 r : request) {
            if (r.getCaptureImageIndex() < 0 || r.getCaptureImageIndex() >= captureSize) {
                throw new BusinessBaseException(ErrorCode.WISH_CAPTURE_IMAGE_INVALID);
            }
            WishCosmeticsRequest.ProductImage p = r.getProductImage();
            if (p.getType() == Type.DIRECT) {
                //인덱스 범위가 올바르지 않은 경우
                if (p.getDirectImageIndex() < 0 || p.getDirectImageIndex() >= directSize) {
                    throw new BusinessBaseException(ErrorCode.WISH_DIRECT_IMAGE_INVALID);
                }
            }
        }
    }
}
