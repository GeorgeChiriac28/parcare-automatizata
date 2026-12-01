package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Verifica StergereListener (@PreRemove): datele active nu pot fi sterse.
@SpringBootTest
@Transactional
class StergereListenerTest {

    private final NumarInmatriculare numar = new NumarInmatriculare("IS 12 ABC");

    @Autowired
    private SesiuneParcareRepository sesiuneRepository;

    @Autowired
    private AbonamentRepository abonamentRepository;

    @Test
    void sesiuneaActivaNuPoateFiStearsa() {
        SesiuneParcare sesiune = new SesiuneParcare(numar, LocalDate.of(2026, 11, 9).atTime(10, 0), 1L);
        sesiuneRepository.save(sesiune);

        // Spring poate "imbraca" exceptia in alta, asa ca verificam doar ca stergerea e refuzata
        assertThrows(RuntimeException.class, () -> sesiuneRepository.delete(sesiune));
    }

    @Test
    void sesiuneaInchisaPoateFiStearsa() {
        SesiuneParcare sesiune = new SesiuneParcare(numar, LocalDate.of(2026, 11, 9).atTime(10, 0), 1L);
        sesiune.setOraIesire(LocalDate.of(2026, 11, 9).atTime(12, 0));
        sesiune.setStare(StareSesiune.INCHISA);
        sesiuneRepository.save(sesiune);

        sesiuneRepository.delete(sesiune);

        assertFalse(sesiuneRepository.existsById(sesiune.getId()));
    }

    @Test
    void abonamentulActivNuPoateFiSters() {
        // un abonament nou este ACTIV (asa il face constructorul)
        Abonament abonament = new Abonament(1L, numar, 1L, true);
        abonamentRepository.save(abonament);

        assertThrows(RuntimeException.class, () -> abonamentRepository.delete(abonament));
    }
}
