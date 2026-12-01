package ro.parcare.parcare_automatizate.domain.factory;

import org.springframework.stereotype.Component;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.PlataAbonament;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class AbonamentFactoryImpl implements AbonamentFactory {

    private long urmatorulId = 1;

    @Override
    public Abonament creeazaAbonament(Long idSofer, NumarInmatriculare nrAuto, Long idLoc, boolean reinnoireAutomata,
                                      LocalDate dataInceput, BigDecimal pret) {
        Abonament abonament = new Abonament(idSofer, nrAuto, idLoc, reinnoireAutomata);
        abonament.setId(urmatorulId);
        urmatorulId++;

        abonament.adaugaPlata(creeazaPlata(dataInceput, pret));
        abonament.setDataCreare(LocalDateTime.now());
        return abonament;
    }

    @Override
    public PlataAbonament creeazaPlataUrmatoare(Abonament abonament, BigDecimal pret) {
        List<PlataAbonament> plati = abonament.getPlati();
        PlataAbonament ultima = plati.get(plati.size() - 1);
        LocalDate inceput = ultima.getDataSfarsit().plusDays(1);
        return creeazaPlata(inceput, pret);
    }

    // o luna: de exemplu 1 noiembrie - 30 noiembrie
    private PlataAbonament creeazaPlata(LocalDate inceput, BigDecimal pret) {
        LocalDate sfarsit = inceput.plusMonths(1).minusDays(1);
        return new PlataAbonament(inceput, sfarsit, pret, StarePlata.REUSITA);
    }
}
