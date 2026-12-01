package ro.parcare.parcare_automatizate.services;

import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Sofer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Use case-ul UC5: cumpararea si reinnoirea abonamentelor.
public interface AbonamentWorkflowService {

    // inregistreaza un sofer nou impreuna cu prima lui masina
    Sofer inregistreazaSofer(String nume, String telefon, String email, NumarInmatriculare nrAuto);

    // soferul cu id-ul dat; null daca nu exista
    Sofer gasesteSofer(Long idSofer);

    Abonament cumparaAbonament(Long idSofer, NumarInmatriculare nrAuto, boolean reinnoireAutomata,
                               LocalDate dataInceput);

    // intoarce true daca reinnoirea a reusit
    boolean reinnoieste(Abonament abonament, boolean plataReusita, LocalDateTime acum);

    // abonamentul valabil pentru un numar la o data; null daca nu exista
    Abonament gasesteAbonamentValabil(NumarInmatriculare nrAuto, LocalDate data);

    // reinnoieste automat sau trece pe EXPIRAT abonamentele care nu mai sunt valabile
    void verificaExpirari(LocalDate azi, LocalDateTime acum);

    List<Abonament> getAbonamente();

    List<Sofer> getSoferi();
}
