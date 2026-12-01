package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.parcare.parcare_automatizate.domain.model.Parcare;

// Repository pentru agregatul Parcare.
// Salvarea parcarii salveaza automat si zonele, locurile, tarifele si zilele speciale (cascade).
public interface ParcareRepository extends JpaRepository<Parcare, Long> {

    Parcare findByNume(String nume);

    // aplicatia lucreaza cu o singura parcare: prima salvata
    Parcare findFirstByOrderByIdAsc();
}
