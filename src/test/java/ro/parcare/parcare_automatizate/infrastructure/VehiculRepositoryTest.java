package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Vehicul;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class VehiculRepositoryTest {

    @Autowired
    private VehiculRepository vehiculRepository;

    @Test
    void vehicululCuCardSeGasesteDupaNumar() {
        vehiculRepository.save(new Vehicul(new NumarInmatriculare("IS 12 ABC"), LocalDate.of(2027, 1, 1)));

        Vehicul gasit = vehiculRepository.findByNrAuto(new NumarInmatriculare("IS 12 ABC"));
        assertTrue(gasit.areCardValabil(LocalDate.of(2026, 11, 9)));

        assertNull(vehiculRepository.findByNrAuto(new NumarInmatriculare("B 123 XYZ")));
    }
}
