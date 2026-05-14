package e_one_dot.backend.config;

import e_one_dot.backend.domain.entity.PouchName;
import e_one_dot.backend.repository.PouchNameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// 파우치 이름 더미 데이터
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final PouchNameRepository pouchNameRepository;
    @Override
    public void run(String... args) throws Exception {
        // 1. 기존 데이터를 모두 삭제하여 초기화합니다.
        pouchNameRepository.deleteAllInBatch();
        System.out.println("기존 파우치 이름 데이터를 초기화했습니다.");

        // 2. 새로운 더미 데이터를 삽입합니다.
        List<PouchName> defaultNames = List.of(
                PouchName.builder().name("꾸안꾸 파우치").build(),
                PouchName.builder().name("꾸꾸꾸 파우치").build(),
                PouchName.builder().name("출근용 파우치").build(),
                PouchName.builder().name("데이트 파우치").build(),
                PouchName.builder().name("코덕 파우치").build(),
                PouchName.builder().name("궁극의 코덕용 파우치").build()
        );

        pouchNameRepository.saveAll(defaultNames);
        System.out.println("파우치 이름 더미 데이터 삽입 완료!!!!!!!!!");
    }
}
