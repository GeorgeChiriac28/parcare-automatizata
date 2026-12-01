package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.TipLoc;
import ro.parcare.parcare_automatizate.domain.enums.TipZi;
import ro.parcare.parcare_automatizate.domain.enums.TipZona;
import ro.parcare.parcare_automatizate.domain.model.LocParcare;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.domain.model.Tarif;
import ro.parcare.parcare_automatizate.domain.model.Zona;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// @Transactional: la sfarsitul fiecarui test, tot ce s-a salvat in baza de date se anuleaza
@SpringBootTest
@Transactional
class ParcareRepositoryTest {

    @Autowired
    private ParcareRepository parcareRepository;

    @Test
    void parcareaSeSalveazaImpreunaCuZoneleSiLocurile() {
        Parcare parcare = new Parcare("Parcare Test", "Str. Test 1", 2, 70);
        Zona zona = new Zona("A", TipZona.OCAZIONALI, 2);
        LocParcare loc1 = new LocParcare(1, TipLoc.STANDARD);
        LocParcare loc2 = new LocParcare(2, TipLoc.DIZABILITATI);
        zona.adaugaLoc(loc1);
        zona.adaugaLoc(loc2);
        parcare.adaugaZona(zona);

        parcareRepository.save(parcare);
        parcareRepository.flush();

        // cascade: baza de date a dat id-uri si zonei, si locurilor
        assertNotNull(parcare.getId());
        assertNotNull(zona.getId());
        assertNotNull(loc1.getId());
        assertNotNull(loc2.getId());
    }

    @Test
    void parcareaSeGasesteDupaNume() {
        Parcare parcare = new Parcare("Parcare Test", "Str. Test 1", 1, 70);
        parcare.adaugaTarif(new Tarif(TipZi.LUCRATOARE, new BigDecimal("5.00"), new BigDecimal("25.00"),
                new BigDecimal("100.00"), new BigDecimal("500.00")));
        parcareRepository.save(parcare);

        Parcare gasita = parcareRepository.findByNume("Parcare Test");

        assertEquals("Str. Test 1", gasita.getAdresa());
        assertEquals(1, gasita.getTarife().size());
    }
}
