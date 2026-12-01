package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.time.LocalDateTime;
import java.util.List;

// Repository pentru agregatul SesiuneParcare (impreuna cu platile sesiunii).
public interface SesiuneParcareRepository extends JpaRepository<SesiuneParcare, Long> {

    // sesiunea activa a unei masini (null daca masina nu e in parcare)
    SesiuneParcare findByNrAutoAndStare(NumarInmatriculare nrAuto, StareSesiune stare);

    List<SesiuneParcare> findByStare(StareSesiune stare);

    // sesiunile active a caror perioada platita s-a terminat inainte de o anumita ora
    @Query("select s from SesiuneParcare s where s.stare = :stare and s.valabilPana < :ora")
    List<SesiuneParcare> gasesteSesiuniExpirate(@Param("stare") StareSesiune stare,
                                                @Param("ora") LocalDateTime ora);
}
