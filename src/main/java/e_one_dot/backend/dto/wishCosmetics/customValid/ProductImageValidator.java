package e_one_dot.backend.dto.wishCosmetics.customValid;

import e_one_dot.backend.dto.wishCosmetics.Type;
import e_one_dot.backend.dto.wishCosmetics.WishCosmeticsRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ProductImageValidator implements ConstraintValidator<ValidProductImage, WishCosmeticsRequest.ProductImage> {
    @Override
    public boolean isValid(WishCosmeticsRequest.ProductImage productImage, ConstraintValidatorContext context) {
        if (productImage == null) return true; // null 자체는 다른 @NotNull에서 처리

        Type type = productImage.getType();
        if (type == null) return false;

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        switch (type) {
            case NAVER:
                //네이버 사진 url이 없는 경우 invalid
                if (productImage.getNaverImageUrl() == null || productImage.getNaverImageUrl().isBlank()) {
                    context.buildConstraintViolationWithTemplate("NAVER 타입은 naverImageUrl이 필수입니다.")
                            .addPropertyNode("naverImageUrl")
                            .addConstraintViolation();
                    valid = false;
                }
                break;

            case DIRECT:
                //첨부 사진이 없는 경우 invalid
                if (productImage.getDirectImageIndex() == null) {
                    context.buildConstraintViolationWithTemplate("DIRECT 타입은 directImageIndex가 필수입니다.")
                            .addPropertyNode("directImageIndex")
                            .addConstraintViolation();
                    valid = false;
                }
                break;

            default:
                context.buildConstraintViolationWithTemplate("type은 NAVER 또는 DIRECT만 가능합니다.")
                        .addPropertyNode("type")
                        .addConstraintViolation();
                valid = false;
        }

        return valid;
    }
}
