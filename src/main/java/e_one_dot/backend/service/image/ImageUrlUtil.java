package e_one_dot.backend.service.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ImageUrlUtil {

    @Value("${aws.cloudfront.domain}")
    private String domain;

    //원본 url 생성
    public String getCdnUrl(String key) {
        //리팩토링하기..
        //null 체크 필요
        if (key == null) {
            return key;
        }

        if (key.startsWith("profile_default_img/") || key.startsWith("original/pouch/") || key.startsWith("profile_img/")
                || key.startsWith("my_cosmetics_capture/") || key.startsWith("original/my_product_img/") || key.startsWith("wappen/")
                || key.startsWith("wish_capture_img/") || key.startsWith("original/wish_product_img/")) {
            key = "https://" + domain + "/" + key;
        }
        return key;
    }

    //썸네일용 url 생성
    public String getThumbnailUrl(String key) {
        if (key == null) {
            return key;
        }
        //확장자 webp로 변환
        String webpKey = "";
        System.out.println(key);
        if (key.startsWith("original/")) {
            key = key.replace("original", "thumbnail");
            int dotIndex = key.lastIndexOf('.');
            webpKey = (dotIndex != -1 ? key.substring(0, dotIndex) : key) + ".webp";
            System.out.println(webpKey);
        }
        return "https://" + domain + "/" + webpKey;
    }
}
