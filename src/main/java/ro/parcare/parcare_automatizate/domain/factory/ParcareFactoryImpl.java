package ro.parcare.parcare_automatizate.domain.factory;

import org.springframework.stereotype.Component;
import ro.parcare.parcare_automatizate.domain.enums.TipLoc;
import ro.parcare.parcare_automatizate.domain.enums.TipZi;
import ro.parcare.parcare_automatizate.domain.enums.TipZona;
import ro.parcare.parcare_automatizate.domain.model.LocParcare;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.domain.model.Tarif;
import ro.parcare.parcare_automatizate.domain.model.Zona;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class ParcareFactoryImpl implements ParcareFactory {

    @Override
    public Parcare creeazaParcare(String nume, String adresa,
                                  int locuriAbonati, int locuriOcazionali, int locuriDizabilitati,
                                  int pragMurdarie) {

        // locurile pentru dizabilitati sunt in zona ocazionalilor
        int capacitate = locuriAbonati + locuriOcazionali + locuriDizabilitati;

        // id-urile le da baza de date, la salvare
        Parcare parcare = new Parcare(nume, adresa, capacitate, pragMurdarie);

        int numarLoc = 1;

        // zona A: abonati, toate locurile standard
        Zona zonaAbonati = new Zona("A", TipZona.ABONATI, locuriAbonati);
        for (int i = 0; i < locuriAbonati; i++) {
            zonaAbonati.adaugaLoc(new LocParcare(numarLoc, TipLoc.STANDARD));
            numarLoc++;
        }

        // zona B: ocazionali, mai intai locurile pentru dizabilitati, apoi cele standard
        Zona zonaOcazionali = new Zona("B", TipZona.OCAZIONALI, locuriOcazionali + locuriDizabilitati);
        for (int i = 0; i < locuriDizabilitati; i++) {
            zonaOcazionali.adaugaLoc(new LocParcare(numarLoc, TipLoc.DIZABILITATI));
            numarLoc++;
        }
        for (int i = 0; i < locuriOcazionali; i++) {
            zonaOcazionali.adaugaLoc(new LocParcare(numarLoc, TipLoc.STANDARD));
            numarLoc++;
        }

        parcare.adaugaZona(zonaAbonati);
        parcare.adaugaZona(zonaOcazionali);

        // tarifele de referinta din documentul Sprint 1 (sectiunea 6.5)
        parcare.adaugaTarif(new Tarif(TipZi.LUCRATOARE, new BigDecimal("5.00"), new BigDecimal("25.00"),
                new BigDecimal("100.00"), new BigDecimal("500.00")));
        parcare.adaugaTarif(new Tarif(TipZi.WEEKEND, new BigDecimal("4.00"), new BigDecimal("20.00"),
                new BigDecimal("100.00"), new BigDecimal("500.00")));
        parcare.adaugaTarif(new Tarif(TipZi.EVENIMENT, new BigDecimal("10.00"), new BigDecimal("50.00"),
                new BigDecimal("100.00"), new BigDecimal("500.00")));

        parcare.setDataCreare(LocalDateTime.now());
        return parcare;
    }
}
