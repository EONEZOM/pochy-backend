package e_one_dot.backend.dto.wishCosmetics.customValid;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ProductImageValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidProductImage {

    String message() default "잘못된 상품 이미지 요청입니다.";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
