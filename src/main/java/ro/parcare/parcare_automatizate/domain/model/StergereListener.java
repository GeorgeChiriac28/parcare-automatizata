package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.PreRemove;
import ro.parcare.parcare_automatizate.domain.enums.StareAbonament;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;

// Listener JPA pentru regula de stergere.
// @PreRemove: JPA il apeleaza chiar inainte ca o entitate sa fie stearsa din baza de date.
// Nu lasam sa fie sterse datele care sunt inca in folosinta:
// - o sesiune activa (masina este inca in parcare)
// - un abonament activ (abonatul are inca locul rezervat)
public class StergereListener {

    @PreRemove
    public void inainteDeStergere(Object entitate) {
        if (entitate instanceof SesiuneParcare) {
            SesiuneParcare sesiune = (SesiuneParcare) entitate;
            if (sesiune.getStare() == StareSesiune.ACTIVA) {
                throw new IllegalStateException("Nu se poate sterge o sesiune activa");
            }
        }
        if (entitate instanceof Abonament) {
            Abonament abonament = (Abonament) entitate;
            if (abonament.getStare() == StareAbonament.ACTIV) {
                throw new IllegalStateException("Nu se poate sterge un abonament activ");
            }
        }
    }
}
