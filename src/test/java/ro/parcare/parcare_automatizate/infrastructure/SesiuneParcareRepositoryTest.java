package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.CanalPlata;
import ro.parcare.parcare_automatizate.domain.enums.MetodaPlata;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.PlataSesiune;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@Transactional
class SesiuneParcareRepositoryTest {

    private final LocalDate luni = LocalDate.of(2026, 11, 9);
    private final NumarInmatriculare numar = new NumarInmatriculare("IS 12 ABC");

    @Autowired
    private SesiuneParcareRepository sesiuneRepository;

    @Test
    void sesiuneaSeSalveazaImpreunaCuPlatile() {
        SesiuneParcare sesiune = new SesiuneParcare(numar, luni.atTime(10, 0), 1L);
        PlataSesiune plata = new PlataSesiune(new BigDecimal("10.00"), MetodaPlata.CARD, CanalPlata.TONOMAT,
                StarePlata.REUSITA, luni.atTime(11, 0));
        sesiune.adaugaPlata(plata);

        sesiuneRepository.save(sesiune);
        sesiuneRepository.flush();

        assertNotNull(sesiune.getId());
        assertNotNull(plata.getId());
    }

    @Test
    void sesiuneaActivaSeGasesteDupaNumar() {
        sesiuneRepository.save(new SesiuneParcare(numar, luni.atTime(10, 0), 1L));

        // numarul se poate scrie si cu litere mici; value object-ul il aduce la aceeasi forma
        SesiuneParcare gasita = sesiuneRepository.findByNrAutoAndStare(new NumarInmatriculare("is 12 abc"),
                StareSesiune.ACTIVA);
        assertNotNull(gasita);
        assertEquals(numar, gasita.getNrAuto());

        assertNull(sesiuneRepository.findByNrAutoAndStare(numar, StareSesiune.INCHISA));
    }

    @Test
    void sesiunileExpirateCuQuery() {
        SesiuneParcare expirata = new SesiuneParcare(numar, luni.atTime(10, 0), 1L);
        expirata.setValabilPana(luni.atTime(12, 0));
        SesiuneParcare inRegula = new SesiuneParcare(new NumarInmatriculare("B 123 XYZ"), luni.atTime(10, 0), 2L);
        inRegula.setValabilPana(luni.atTime(18, 0));
        sesiuneRepository.save(expirata);
        sesiuneRepository.save(inRegula);

        List<SesiuneParcare> rezultat = sesiuneRepository.gasesteSesiuniExpirate(StareSesiune.ACTIVA,
                luni.atTime(14, 0));

        assertEquals(1, rezultat.size());
        assertEquals(numar, rezultat.get(0).getNrAuto());
    }
}
