package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.parcare.parcare_automatizate.domain.model.Sofer;

// Repository pentru agregatul Sofer.
public interface SoferRepository extends JpaRepository<Sofer, Long> {

    Sofer findByEmail(String email);
}
