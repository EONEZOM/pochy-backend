package e_one_dot.backend.repository;

import e_one_dot.backend.domain.entity.Pouch;
import e_one_dot.backend.domain.entity.Member;
import e_one_dot.backend.repository.querydsl.PouchCustomRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PouchRepository extends JpaRepository<Pouch, Long>, PouchCustomRepository
{

    List<Pouch> findTop6ByMemberOrderByCreatedDateDesc(Member member);
}
