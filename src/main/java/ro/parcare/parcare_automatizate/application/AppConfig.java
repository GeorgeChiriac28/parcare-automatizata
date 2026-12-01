package ro.parcare.parcare_automatizate.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ro.parcare.parcare_automatizate.domain.factory.ParcareFactory;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.infrastructure.ParcareRepository;

// Clasa de configurare Spring.
// La pornirea aplicatiei, daca baza de date este goala, cream parcarea si o salvam.
// Datele parcarii se citesc din fisierul application.properties.
@Configuration
public class AppConfig {

    // CommandLineRunner: codul din el ruleaza o singura data, imediat dupa ce porneste aplicatia
    @Bean
    public CommandLineRunner creeazaParcarea(ParcareRepository parcareRepository, ParcareFactory parcareFactory,
                                             @Value("${parcare.nume}") String nume,
                                             @Value("${parcare.adresa}") String adresa,
                                             @Value("${parcare.locuri-abonati}") int locuriAbonati,
                                             @Value("${parcare.locuri-ocazionali}") int locuriOcazionali,
                                             @Value("${parcare.locuri-dizabilitati}") int locuriDizabilitati,
                                             @Value("${parcare.prag-murdarie}") int pragMurdarie) {
        return args -> {
            if (parcareRepository.count() == 0) {
                Parcare parcare = parcareFactory.creeazaParcare(nume, adresa, locuriAbonati, locuriOcazionali,
                        locuriDizabilitati, pragMurdarie);
                // cascade: se salveaza si zonele, locurile si tarifele
                parcareRepository.save(parcare);
            }
        };
    }
}
