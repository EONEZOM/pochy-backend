package e_one_dot.backend.config;

import e_one_dot.backend.domain.entity.PouchName;
import e_one_dot.backend.repository.PouchNameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final PouchNameRepository pouchNameRepository;
    @Override
    public void run(String... args) throws Exception {
        // 테이블이 비어있을 때만 더미를 넣도록
        if (pouchNameRepository.count() == 0) {
            List<PouchName> defaultNames = List.of(
                    PouchName.builder().name("꾸안꾸 파우치").build(),
                    PouchName.builder().name("꾸꾸꾸 파우치").build(),
                    PouchName.builder().name("출근용 파우치").build()
            );

            pouchNameRepository.saveAll(defaultNames);
            System.out.println("파우치 이름 더미 데이터 삽입 완료!!!!!!!!!");
        }
    }
}
