package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.CanalPlata;
import ro.parcare.parcare_automatizate.domain.enums.MetodaPlata;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Plata;
import ro.parcare.parcare_automatizate.domain.model.PlataAbonament;
import ro.parcare.parcare_automatizate.domain.model.PlataSesiune;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Testeaza ierarhia de plati (@Inheritance): ambele tipuri de plati stau in acelasi tabel.
@SpringBootTest
@Transactional
class PlataRepositoryTest {

    private final LocalDate luni = LocalDate.of(2026, 11, 9);

    @Autowired
    private PlataRepository plataRepository;

    @Autowired
    private SesiuneParcareRepository sesiuneRepository;

    @Autowired
    private AbonamentRepository abonamentRepository;

    // o sesiune cu o plata reusita de 10 lei si una esuata de 5 lei,
    // plus un abonament platit in aceeasi zi (500 lei)
    private void salveazaPlati() {
        SesiuneParcare sesiune = new SesiuneParcare(new NumarInmatriculare("IS 12 ABC"), luni.atTime(9, 0), 1L);
        sesiune.adaugaPlata(new PlataSesiune(new BigDecimal("10.00"), MetodaPlata.CARD, CanalPlata.TONOMAT,
                StarePlata.REUSITA, luni.atTime(11, 0)));
        sesiune.adaugaPlata(new PlataSesiune(new BigDecimal("5.00"), MetodaPlata.CARD, CanalPlata.TONOMAT,
                StarePlata.ESUATA, luni.atTime(11, 5)));
        sesiuneRepository.save(sesiune);

        Abonament abonament = new Abonament(1L, new NumarInmatriculare("B 123 XYZ"), 2L, true);
        abonament.adaugaPlata(new PlataAbonament(luni, luni.plusMonths(1).minusDays(1),
                new BigDecimal("500.00"), StarePlata.REUSITA));
        abonamentRepository.save(abonament);
    }

    @Test
    void ambeleTipuriDePlatiSuntInAcelasiTabel() {
        salveazaPlati();
        List<Plata> plati = plataRepository.findAll();

        assertEquals(3, plati.size());
        int platiSesiune = 0;
        int platiAbonament = 0;
        for (Plata plata : plati) {
            if (plata instanceof PlataSesiune) {
                platiSesiune++;
            }
            if (plata instanceof PlataAbonament) {
                platiAbonament++;
            }
        }
        assertEquals(2, platiSesiune);
        assertEquals(1, platiAbonament);
    }

    @Test
    void sumaPlatilorReusiteDintrOZi() {
        salveazaPlati();

        // 10 lei (sesiune) + 500 lei (abonament); plata esuata nu se aduna
        BigDecimal suma = plataRepository.sumaPlatilor(StarePlata.REUSITA, luni.atStartOfDay(),
                luni.plusDays(1).atStartOfDay());
        assertEquals(0, new BigDecimal("510.00").compareTo(suma));
    }

    @Test
    void faraPlatiSumaEsteNull() {
        assertNull(plataRepository.sumaPlatilor(StarePlata.REUSITA, luni.atStartOfDay(),
                luni.plusDays(1).atStartOfDay()));
    }

    @Test
    void cautareDupaStare() {
        salveazaPlati();
        assertTrue(plataRepository.findByStare(StarePlata.ESUATA).get(0) instanceof PlataSesiune);
    }
}
