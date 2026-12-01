package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.StareAbonament;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.PlataAbonament;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class AbonamentRepositoryTest {

    private final NumarInmatriculare numar = new NumarInmatriculare("IS 12 ABC");

    @Autowired
    private AbonamentRepository abonamentRepository;

    private Abonament creeazaAbonament(Long idSofer, NumarInmatriculare nrAuto, Long idLoc) {
        Abonament abonament = new Abonament(idSofer, nrAuto, idLoc, true);
        abonament.adaugaPlata(new PlataAbonament(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
                new BigDecimal("500.00"), StarePlata.REUSITA));
        return abonament;
    }

    @Test
    void abonamentulSeSalveazaImpreunaCuPlatile() {
        Abonament abonament = creeazaAbonament(1L, numar, 1L);
        abonamentRepository.save(abonament);
        abonamentRepository.flush();

        assertNotNull(abonament.getId());
        assertNotNull(abonament.getPlati().get(0).getId());
    }

    @Test
    void cautareDupaNumarSiDupaSofer() {
        abonamentRepository.save(creeazaAbonament(1L, numar, 1L));
        abonamentRepository.save(creeazaAbonament(2L, new NumarInmatriculare("B 123 XYZ"), 2L));

        assertEquals(1, abonamentRepository.findByNrAuto(numar).size());
        assertEquals(1, abonamentRepository.findByIdSofer(2L).size());
    }

    @Test
    void numaraAbonamenteleActive() {
        Abonament activ = creeazaAbonament(1L, numar, 1L);
        Abonament expirat = creeazaAbonament(2L, new NumarInmatriculare("B 123 XYZ"), 2L);
        expirat.setStare(StareAbonament.EXPIRAT);
        abonamentRepository.save(activ);
        abonamentRepository.save(expirat);

        assertEquals(1, abonamentRepository.countByStare(StareAbonament.ACTIV));
    }
}
