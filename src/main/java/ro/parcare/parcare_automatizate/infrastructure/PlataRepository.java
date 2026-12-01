package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.model.Plata;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Repository folosit pentru rapoarte: vede toate platile, de sesiune si de abonament,
// pentru ca ele stau in acelasi tabel (@Inheritance).
public interface PlataRepository extends JpaRepository<Plata, Long> {

    List<Plata> findByStare(StarePlata stare);

    // suma platilor cu o anumita stare intr-un interval; null daca nu exista plati
    @Query("select sum(p.suma) from Plata p where p.stare = :stare and p.data >= :inceput and p.data < :sfarsit")
    BigDecimal sumaPlatilor(@Param("stare") StarePlata stare,
                            @Param("inceput") LocalDateTime inceput,
                            @Param("sfarsit") LocalDateTime sfarsit);
}
