package ro.parcare.parcare_automatizate.domain.factory;

import org.springframework.stereotype.Component;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.time.LocalDateTime;

@Component
public class SesiuneFactoryImpl implements SesiuneFactory {

    @Override
    public SesiuneParcare creeazaSesiune(NumarInmatriculare nrAuto, LocalDateTime oraIntrare, Long idLoc) {
        // constructorul pune deja starea ACTIVA
        // id-ul il da baza de date, la salvare
        SesiuneParcare sesiune = new SesiuneParcare(nrAuto, oraIntrare, idLoc);
        sesiune.setDataCreare(LocalDateTime.now());
        return sesiune;
    }
}
