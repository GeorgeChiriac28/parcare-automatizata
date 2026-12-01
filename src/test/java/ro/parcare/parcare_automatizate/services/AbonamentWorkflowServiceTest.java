package ro.parcare.parcare_automatizate.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import ro.parcare.parcare_automatizate.domain.enums.StareAbonament;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Sofer;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "parcare.locuri-abonati=2",
        "parcare.locuri-ocazionali=2",
        "parcare.locuri-dizabilitati=1"
})
// fiecare test porneste cu o aplicatie noua, ca datele din memorie sa nu treaca dintr-un test in altul
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AbonamentWorkflowServiceTest {

    private final LocalDate inceput = LocalDate.of(2026, 11, 1);

    @Autowired
    private NotificareService notificari;

    @Autowired
    private AbonamentWorkflowService abonamente;

    // inregistreaza un sofer cu masina data si ii cumpara un abonament
    private Abonament cumparaPentru(String numar, boolean reinnoireAutomata) {
        NumarInmatriculare nrAuto = new NumarInmatriculare(numar);
        Sofer sofer = abonamente.inregistreazaSofer("Ion Popescu", "0712345678", "ion@exemplu.ro", nrAuto);
        return abonamente.cumparaAbonament(sofer.getId(), nrAuto, reinnoireAutomata, inceput);
    }

    @Test
    void abonamentulApartineSoferului() {
        NumarInmatriculare nrAuto = new NumarInmatriculare("IS 12 ABC");
        Sofer sofer = abonamente.inregistreazaSofer("Ion Popescu", "0712345678", "ion@exemplu.ro", nrAuto);
        Abonament abonament = abonamente.cumparaAbonament(sofer.getId(), nrAuto, true, inceput);

        assertEquals(sofer.getId(), abonament.getIdSofer());
    }

    @Test
    void nuSePoateCumparaAbonamentPentruMasinaAltcuiva() {
        // regula A9: masina B 123 XYZ nu este a acestui sofer
        Sofer sofer = abonamente.inregistreazaSofer("Ion Popescu", "0712345678", "ion@exemplu.ro",
                new NumarInmatriculare("IS 12 ABC"));

        assertThrows(IllegalArgumentException.class, () -> abonamente.cumparaAbonament(sofer.getId(),
                new NumarInmatriculare("B 123 XYZ"), true, inceput));
    }

    @Test
    void abonamentulNouEsteActivSiCosta500DeLei() {
        Abonament abonament = cumparaPentru("IS 12 ABC", true);

        assertEquals(StareAbonament.ACTIV, abonament.getStare());
        assertEquals(new BigDecimal("500.00"), abonament.getPerioade().get(0).getSuma());
    }

    @Test
    void doiAbonatiPrimescLocuriDiferite() {
        Abonament primul = cumparaPentru("IS 11 AAA", true);
        Abonament alDoilea = cumparaPentru("IS 22 BBB", true);

        assertNotEquals(primul.getIdLoc(), alDoilea.getIdLoc());
    }

    @Test
    void candLocurileSuntOcupateNuSeMaiVandAbonamente() {
        cumparaPentru("IS 11 AAA", true);
        cumparaPentru("IS 22 BBB", true);

        assertThrows(IllegalStateException.class,
                () -> cumparaPentru("IS 33 CCC", true));
    }

    @Test
    void reinnoireaReusitaAdaugaOLuna() {
        Abonament abonament = cumparaPentru("IS 12 ABC", false);
        assertTrue(abonamente.reinnoieste(abonament, true, LocalDate.of(2026, 11, 30).atTime(20, 0)));

        assertTrue(abonament.esteValabil(LocalDate.of(2026, 12, 15)));
    }

    @Test
    void reinnoireaEsuataTrimiteNotificare() {
        Abonament abonament = cumparaPentru("IS 12 ABC", false);
        assertFalse(abonamente.reinnoieste(abonament, false, LocalDate.of(2026, 11, 30).atTime(20, 0)));

        assertFalse(abonament.esteValabil(LocalDate.of(2026, 12, 15)));
        assertEquals(TipNotificare.PLATA_ESUATA, notificari.nerezolvate().get(0).getTip());
    }

    @Test
    void abonamentulFaraReinnoireExpira() {
        Abonament abonament = cumparaPentru("IS 12 ABC", false);
        abonamente.verificaExpirari(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1).atTime(0, 5));

        assertEquals(StareAbonament.EXPIRAT, abonament.getStare());
    }

    @Test
    void abonamentulCuReinnoireAutomataContinua() {
        Abonament abonament = cumparaPentru("IS 12 ABC", true);
        abonamente.verificaExpirari(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1).atTime(0, 5));

        assertEquals(StareAbonament.ACTIV, abonament.getStare());
        assertTrue(abonament.esteValabil(LocalDate.of(2026, 12, 1)));
    }
}
