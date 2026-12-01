package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.parcare.parcare_automatizate.domain.enums.StareAbonament;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;

import java.util.List;

// Repository pentru agregatul Abonament (impreuna cu platile lunare).
public interface AbonamentRepository extends JpaRepository<Abonament, Long> {

    List<Abonament> findByNrAuto(NumarInmatriculare nrAuto);

    List<Abonament> findByStare(StareAbonament stare);

    List<Abonament> findByIdSofer(Long idSofer);

    long countByStare(StareAbonament stare);
}
