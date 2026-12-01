package ro.parcare.parcare_automatizate.domain.factory;

import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;

import java.time.LocalDateTime;

// Construieste agregatul SesiuneParcare cand o masina intra in parcare.
public interface SesiuneFactory {

    SesiuneParcare creeazaSesiune(NumarInmatriculare nrAuto, LocalDateTime oraIntrare, Long idLoc);
}
