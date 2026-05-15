package e_one_dot.backend.service.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ImageUrlUtil {

    @Value("${aws.cloudfront.domain}")
    private String domain;

    public String getCdnUrl(String key) {
        //리팩토링하기..
        //null 체크 필요
        if (key == null) {
            return key;
        }

        if (key.startsWith("profile_default_img/") || key.startsWith("pouch/") || key.startsWith("profile_img/")
                || key.startsWith("my_cosmetics_capture/") || key.startsWith("my_product_img/") || key.startsWith("wappen/")
                || key.startsWith("wish_capture_img/") || key.startsWith("wish_product_img/")) {
            key = "https://" + domain + "/" + key;
        }
        return key;
    }
}
