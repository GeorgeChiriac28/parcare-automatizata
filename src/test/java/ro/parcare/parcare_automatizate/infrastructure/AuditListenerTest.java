package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Verifica AuditListener: datele de audit se completeaza singure la salvare (@PrePersist)
// si la modificare (@PreUpdate).
@SpringBootTest
@Transactional
class AuditListenerTest {

    private final NumarInmatriculare numar = new NumarInmatriculare("IS 12 ABC");

    @Autowired
    private ParcareRepository parcareRepository;

    @Autowired
    private SesiuneParcareRepository sesiuneRepository;

    @Autowired
    private AbonamentRepository abonamentRepository;

    @Test
    void laSalvareSeCompleteazaDataCrearii() {
        Parcare parcare = new Parcare("Parcare Test", "Str. Test 1", 1, 70);
        // inainte de salvare nu are date de audit
        assertNull(parcare.getDataCreare());

        parcareRepository.save(parcare);

        assertNotNull(parcare.getDataCreare());
        assertEquals(parcare.getDataCreare(), parcare.getDataModificare());
    }

    @Test
    void sesiuneaSiAbonamentulPrimescDataCrearii() {
        SesiuneParcare sesiune = new SesiuneParcare(numar, LocalDate.of(2026, 11, 9).atTime(10, 0), 1L);
        Abonament abonament = new Abonament(1L, numar, 1L, true);

        sesiuneRepository.save(sesiune);
        abonamentRepository.save(abonament);

        assertNotNull(sesiune.getDataCreare());
        assertNotNull(abonament.getDataCreare());
    }

    @Test
    void laModificareSeActualizeazaDataModificarii() {
        SesiuneParcare sesiune = new SesiuneParcare(numar, LocalDate.of(2026, 11, 9).atTime(10, 0), 1L);
        sesiuneRepository.save(sesiune);
        sesiuneRepository.flush();
        LocalDateTime dataCreare = sesiune.getDataCreare();

        // punem o data veche, ca sa vedem ca listener-ul o inlocuieste
        LocalDateTime dataVeche = LocalDateTime.of(2000, 1, 1, 0, 0);
        sesiune.setDataModificare(dataVeche);
        sesiune.setOraIesire(LocalDate.of(2026, 11, 9).atTime(12, 0));
        sesiune.setStare(StareSesiune.INCHISA);
        // flush: modificarile se scriu in baza de date, iar inainte se apeleaza @PreUpdate
        sesiuneRepository.flush();

        assertTrue(sesiune.getDataModificare().isAfter(dataVeche));
        // data crearii ramane aceeasi
        assertEquals(dataCreare, sesiune.getDataCreare());
    }
}
