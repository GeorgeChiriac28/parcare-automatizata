package ro.parcare.parcare_automatizate.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.CanalPlata;
import ro.parcare.parcare_automatizate.domain.enums.MetodaPlata;
import ro.parcare.parcare_automatizate.domain.enums.StareLoc;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.enums.TipPerioada;
import ro.parcare.parcare_automatizate.domain.enums.TipZi;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.domain.model.Sofer;
import ro.parcare.parcare_automatizate.infrastructure.ParcareRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "parcare.locuri-abonati=2",
        "parcare.locuri-ocazionali=2",
        "parcare.locuri-dizabilitati=1"
})
// @Transactional: la sfarsitul fiecarui test, tot ce s-a salvat in baza de date se anuleaza,
// asa ca fiecare test porneste cu parcarea goala
@Transactional
class AdministrareWorkflowServiceTest {

    private final LocalDate luni = LocalDate.of(2026, 11, 9);
    private final NumarInmatriculare numar = new NumarInmatriculare("IS 12 ABC");

    @Autowired
    private ParcareRepository parcareRepository;

    @Autowired
    private AbonamentWorkflowService abonamente;

    @Autowired
    private ParcareWorkflowService workflow;

    @Autowired
    private AdministrareWorkflowService administrare;

    @Test
    void locRezervatOcupatDeAltcinevaGenereazaNotificare() {
        // regula A7: abonatul nu e in parcare, dar senzorul spune ca locul lui e ocupat
        Sofer sofer = abonamente.inregistreazaSofer("Ion Popescu", "0712345678", "ion@exemplu.ro", numar);
        Abonament abonament = abonamente.cumparaAbonament(sofer.getId(), numar, true, LocalDate.of(2026, 11, 1));
        int numarLoc = parcare().gasesteLoc(abonament.getIdLoc()).getNumar();

        administrare.raporteazaSenzor(numarLoc, StareLoc.OCUPAT, luni.atTime(10, 0));

        assertEquals(1, administrare.notificariNerezolvate().size());
        assertEquals(TipNotificare.LOC_OCUPAT_INCORECT, administrare.notificariNerezolvate().get(0).getTip());
    }

    @Test
    void abonatulParcatPeAltLocGenereazaNotificare() {
        // regula A8: abonatul a intrat, dar senzorul spune ca locul lui e liber
        Sofer sofer = abonamente.inregistreazaSofer("Ion Popescu", "0712345678", "ion@exemplu.ro", numar);
        Abonament abonament = abonamente.cumparaAbonament(sofer.getId(), numar, true, LocalDate.of(2026, 11, 1));
        workflow.intrare(numar, luni.atTime(8, 0));
        int numarLoc = parcare().gasesteLoc(abonament.getIdLoc()).getNumar();

        administrare.raporteazaSenzor(numarLoc, StareLoc.LIBER, luni.atTime(8, 5));

        assertEquals(1, administrare.notificariNerezolvate().size());
    }

    @Test
    void murdariaPestePragAnuntaAdministratorul() {
        administrare.raporteazaMurdarie(50, luni.atTime(9, 0));
        assertEquals(0, administrare.notificariNerezolvate().size());

        administrare.raporteazaMurdarie(85, luni.atTime(9, 30));
        assertEquals(1, administrare.notificariNerezolvate().size());
    }

    @Test
    void notificareaRezolvataNuMaiApare() {
        administrare.raporteazaMurdarie(85, luni.atTime(9, 30));
        Long id = administrare.notificariNerezolvate().get(0).getId();

        administrare.rezolvaNotificare(id);
        assertEquals(0, administrare.notificariNerezolvate().size());
    }

    @Test
    void inZiuaCuEvenimentSeFolosesteTarifulDeEveniment() {
        administrare.adaugaZiSpeciala(luni, "Concert");
        workflow.intrare(numar, luni.atTime(10, 0));

        // o ora la tarif de eveniment = 10 lei
        assertEquals(new BigDecimal("10.00"), workflow.sumaDePlata(numar, TipPerioada.ORA, luni.atTime(10, 40)));
    }

    @Test
    void administratorulPoateSchimbaTariful() {
        administrare.modificaTarif(TipZi.LUCRATOARE, new BigDecimal("6.00"), new BigDecimal("30.00"),
                new BigDecimal("120.00"), new BigDecimal("550.00"));
        workflow.intrare(numar, luni.atTime(10, 0));

        assertEquals(new BigDecimal("6.00"), workflow.sumaDePlata(numar, TipPerioada.ORA, luni.atTime(10, 40)));
    }

    @Test
    void tarifulNuPoateFiZero() {
        // regula V4
        assertThrows(IllegalArgumentException.class, () -> administrare.modificaTarif(TipZi.LUCRATOARE,
                BigDecimal.ZERO, new BigDecimal("30.00"), new BigDecimal("120.00"), new BigDecimal("550.00")));
    }

    @Test
    void raportulDeIncasari() {
        workflow.intrare(numar, luni.atTime(10, 0));
        workflow.plateste(numar, TipPerioada.ORA, MetodaPlata.CARD, CanalPlata.TONOMAT, true, luni.atTime(11, 10));

        // compareTo compara doar valoarea (10 = 10.00)
        assertEquals(0, new BigDecimal("10.00").compareTo(administrare.raportIncasari(luni)));
    }

    // parcarea salvata in baza de date la pornirea aplicatiei
    private Parcare parcare() {
        return parcareRepository.findFirstByOrderByIdAsc();
    }
}
