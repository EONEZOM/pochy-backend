package e_one_dot.backend.service.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ImageUrlUtil {

    @Value("${aws.cloudfront.domain}")
    private String domain;

    public String getCdnUrl(String key) {
        return key == null? null : "https://" + domain + "/" + key;
    }
}
