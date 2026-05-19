package e_one_dot.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.AbstractJackson2HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final MappingJackson2HttpMessageConverter jacksonMessageConverter;

    public WebConfig(MappingJackson2HttpMessageConverter jacksonMessageConverter) {
        this.jacksonMessageConverter = jacksonMessageConverter;
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // application/octet-stream 직렬화 지원을 위해 추가
        converters.add(new AbstractJackson2HttpMessageConverter(
                jacksonMessageConverter.getObjectMapper(),
                new MediaType("application", "octet-stream")) {});
    }



    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(
                List.of(
                        "https://pochy.vercel.app",
                        "http://localhost:3000",
                        "https://api.pochy.shop"
                )
        );
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);  //true면 addAllowedOriginPattern("*") 사용 불가 -> 도메인 명시해야함

        //파일 다운로드 시 cors 문제로 content-disposition이 안 담겨오는 문제 해결
        //exposeHeader에 content-disposition 추가
        List<String> exposeHeaders = new ArrayList<>();
        exposeHeaders.add("Content-Disposition");
        configuration.setExposedHeaders(exposeHeaders);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
