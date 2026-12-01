package ro.parcare.parcare_automatizate.domain.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import ro.parcare.parcare_automatizate.domain.enums.CanalPlata;
import ro.parcare.parcare_automatizate.domain.enums.MetodaPlata;
import ro.parcare.parcare_automatizate.domain.enums.StareLoc;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.enums.TipLoc;
import ro.parcare.parcare_automatizate.domain.enums.TipZona;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Teste pentru regulile de validare scrise ca adnotari in entitati
// si pentru metodele simple din entitati.
class EntitatiTest {

    // obiectul care verifica adnotarile (@NotNull, @Positive etc.)
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void parcareCorectaNuAreErori() {
        Parcare parcare = new Parcare("Parcare Centru", "Str. Lapusneanu 10", 20, 70);
        Set<ConstraintViolation<Parcare>> erori = validator.validate(parcare);
        assertTrue(erori.isEmpty());
    }

    @Test
    void parcareCuPragDeMurdariePeste100NuEsteValida() {
        // regula V8
        Parcare parcare = new Parcare("Parcare Centru", "Str. Lapusneanu 10", 20, 150);
        Set<ConstraintViolation<Parcare>> erori = validator.validate(parcare);
        assertEquals(1, erori.size());
    }

    @Test
    void parcareFaraLocuriNuEsteValida() {
        // regula V2
        Parcare parcare = new Parcare("Parcare Centru", "Str. Lapusneanu 10", 0, 70);
        Set<ConstraintViolation<Parcare>> erori = validator.validate(parcare);
        assertEquals(1, erori.size());
    }

    @Test
    void sesiuneCuIesireInainteDeIntrareNuEsteValida() {
        // regula V5
        SesiuneParcare sesiune = new SesiuneParcare(new NumarInmatriculare("IS 12 ABC"),
                LocalDateTime.of(2026, 11, 10, 12, 0), 1L);
        sesiune.setOraIesire(LocalDateTime.of(2026, 11, 10, 11, 0));
        Set<ConstraintViolation<SesiuneParcare>> erori = validator.validate(sesiune);
        assertEquals(1, erori.size());
    }

    @Test
    void plataCuSumaZeroNuEsteValida() {
        // regula V6
        PlataSesiune plata = new PlataSesiune(BigDecimal.ZERO, MetodaPlata.CARD, CanalPlata.TONOMAT,
                StarePlata.REUSITA, LocalDateTime.now());
        Set<ConstraintViolation<PlataSesiune>> erori = validator.validate(plata);
        assertEquals(1, erori.size());
    }

    @Test
    void perioadaMaiLungaDeOLunaNuEsteValida() {
        // regula V7
        PlataAbonament perioada = new PlataAbonament(LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 12, 15), new BigDecimal("500"), StarePlata.REUSITA);
        Set<ConstraintViolation<PlataAbonament>> erori = validator.validate(perioada);
        assertEquals(1, erori.size());
    }

    @Test
    void locuriLibereSeNumaraDoarInZonaCeruta() {
        // regula C5
        Parcare parcare = new Parcare("Parcare Centru", "Str. Lapusneanu 10", 3, 70);

        Zona ocazionali = new Zona("B", TipZona.OCAZIONALI, 2);
        ocazionali.adaugaLoc(new LocParcare(1, TipLoc.STANDARD));
        LocParcare locOcupat = new LocParcare(2, TipLoc.STANDARD);
        locOcupat.setStare(StareLoc.OCUPAT);
        ocazionali.adaugaLoc(locOcupat);

        Zona abonati = new Zona("A", TipZona.ABONATI, 1);
        abonati.adaugaLoc(new LocParcare(3, TipLoc.STANDARD));

        parcare.adaugaZona(ocazionali);
        parcare.adaugaZona(abonati);

        assertEquals(1, parcare.locuriLibere(TipZona.OCAZIONALI));
        assertEquals(1, parcare.locuriLibere(TipZona.ABONATI));
    }

    @Test
    void abonamentulEsteValabilDoarInPerioadaPlatita() {
        Abonament abonament = new Abonament(1L, new NumarInmatriculare("IS 12 ABC"), 3L, true);
        abonament.adaugaPlata(new PlataAbonament(LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30), new BigDecimal("500"), StarePlata.REUSITA));

        assertTrue(abonament.esteValabil(LocalDate.of(2026, 11, 15)));
        assertFalse(abonament.esteValabil(LocalDate.of(2026, 12, 5)));
    }

    @Test
    void soferCuEmailGresitNuEsteValid() {
        // regula V9
        Sofer sofer = new Sofer("Ion Popescu", "0712345678", "email-gresit");
        Set<ConstraintViolation<Sofer>> erori = validator.validate(sofer);
        assertEquals(1, erori.size());
    }

    @Test
    void soferulPoateAveaMaiMulteMasini() {
        Sofer sofer = new Sofer("Ion Popescu", "0712345678", "ion@exemplu.ro");
        sofer.adaugaVehicul(new NumarInmatriculare("IS 12 ABC"));
        sofer.adaugaVehicul(new NumarInmatriculare("B 123 XYZ"));

        assertEquals(2, sofer.getVehicule().size());
        assertTrue(sofer.areVehicul(new NumarInmatriculare("B 123 XYZ")));
        assertFalse(sofer.areVehicul(new NumarInmatriculare("CJ 07 AAA")));
    }
}
