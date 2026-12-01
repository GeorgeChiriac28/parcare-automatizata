package ro.parcare.parcare_automatizate.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ro.parcare.parcare_automatizate.domain.factory.ParcareFactory;
import ro.parcare.parcare_automatizate.domain.model.Parcare;

// Clasa de configurare Spring.
// Aici spunem ce parcare foloseste aplicatia; serviciile o primesc automat prin constructor.
// Datele parcarii se citesc din fisierul application.properties.
@Configuration
public class AppConfig {

    @Bean
    public Parcare parcare(ParcareFactory parcareFactory,
                           @Value("${parcare.nume}") String nume,
                           @Value("${parcare.adresa}") String adresa,
                           @Value("${parcare.locuri-abonati}") int locuriAbonati,
                           @Value("${parcare.locuri-ocazionali}") int locuriOcazionali,
                           @Value("${parcare.locuri-dizabilitati}") int locuriDizabilitati,
                           @Value("${parcare.prag-murdarie}") int pragMurdarie) {
        // in Sprint 3 parcarea va fi citita din baza de date
        return parcareFactory.creeazaParcare(nume, adresa, locuriAbonati, locuriOcazionali,
                locuriDizabilitati, pragMurdarie);
    }
}
