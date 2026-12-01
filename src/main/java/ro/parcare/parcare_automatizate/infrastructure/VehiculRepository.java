package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Vehicul;

// Repository pentru agregatul Vehicul (masinile cu card pentru persoane cu dizabilitati).
public interface VehiculRepository extends JpaRepository<Vehicul, Long> {

    Vehicul findByNrAuto(NumarInmatriculare nrAuto);
}
