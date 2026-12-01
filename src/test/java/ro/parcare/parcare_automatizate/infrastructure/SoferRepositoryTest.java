package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Sofer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class SoferRepositoryTest {

    @Autowired
    private SoferRepository soferRepository;

    @Test
    void soferulSeSalveazaCuMasinile() {
        Sofer sofer = new Sofer("Ion Popescu", "0712345678", "ion@exemplu.ro");
        sofer.adaugaVehicul(new NumarInmatriculare("IS 12 ABC"));
        sofer.adaugaVehicul(new NumarInmatriculare("B 123 XYZ"));
        soferRepository.save(sofer);

        Sofer gasit = soferRepository.findByEmail("ion@exemplu.ro");

        assertEquals("Ion Popescu", gasit.getNume());
        assertEquals(2, gasit.getVehicule().size());
        assertTrue(gasit.areVehicul(new NumarInmatriculare("B 123 XYZ")));
    }
}
