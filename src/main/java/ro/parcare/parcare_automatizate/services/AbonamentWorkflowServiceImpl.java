package ro.parcare.parcare_automatizate.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.StareAbonament;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.enums.TipZona;
import ro.parcare.parcare_automatizate.domain.factory.AbonamentFactory;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.LocParcare;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.domain.model.PlataAbonament;
import ro.parcare.parcare_automatizate.domain.model.Sofer;
import ro.parcare.parcare_automatizate.domain.model.Zona;
import ro.parcare.parcare_automatizate.domain.services.AuditService;
import ro.parcare.parcare_automatizate.domain.services.CalculService;
import ro.parcare.parcare_automatizate.domain.services.ValidareService;
import ro.parcare.parcare_automatizate.infrastructure.AbonamentRepository;
import ro.parcare.parcare_automatizate.infrastructure.ParcareRepository;
import ro.parcare.parcare_automatizate.infrastructure.SoferRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// @Transactional: fiecare metoda lucreaza intr-o tranzactie cu baza de date.
// Obiectele citite prin repository sunt urmarite de JPA: daca le modificam,
// modificarile se salveaza singure la sfarsitul tranzactiei. Apelam save() doar pentru obiecte noi.
@Service
@Transactional
public class AbonamentWorkflowServiceImpl implements AbonamentWorkflowService {

    private final ParcareRepository parcareRepository;
    private final AbonamentRepository abonamentRepository;
    private final SoferRepository soferRepository;
    private final AbonamentFactory abonamentFactory;
    private final ValidareService validare;
    private final CalculService calcul;
    private final NotificareService notificari;
    private final AuditService audit;

    // Spring ne da singur obiectele de care avem nevoie (prin constructor)
    public AbonamentWorkflowServiceImpl(ParcareRepository parcareRepository,
                                        AbonamentRepository abonamentRepository,
                                        SoferRepository soferRepository, AbonamentFactory abonamentFactory,
                                        ValidareService validare, CalculService calcul,
                                        NotificareService notificari, AuditService audit) {
        this.parcareRepository = parcareRepository;
        this.abonamentRepository = abonamentRepository;
        this.soferRepository = soferRepository;
        this.abonamentFactory = abonamentFactory;
        this.validare = validare;
        this.calcul = calcul;
        this.notificari = notificari;
        this.audit = audit;
    }

    @Override
    public Sofer inregistreazaSofer(String nume, String telefon, String email, NumarInmatriculare nrAuto) {
        Sofer sofer = new Sofer(nume, telefon, email);
        sofer.adaugaVehicul(nrAuto);
        return soferRepository.save(sofer);
    }

    @Override
    public Sofer gasesteSofer(Long idSofer) {
        return soferRepository.findById(idSofer).orElse(null);
    }

    @Override
    public Abonament cumparaAbonament(Long idSofer, NumarInmatriculare nrAuto, boolean reinnoireAutomata,
                                      LocalDate dataInceput) {
        // regula A9
        Sofer sofer = gasesteSofer(idSofer);
        if (!validare.soferulDetineVehiculul(sofer, nrAuto)) {
            throw new IllegalArgumentException("Vehiculul " + nrAuto + " nu apartine soferului");
        }
        if (gasesteAbonamentValabil(nrAuto, dataInceput) != null) {
            throw new IllegalStateException("Vehiculul " + nrAuto + " are deja un abonament valabil");
        }
        // regula A3
        Parcare parcare = parcareRepository.findFirstByOrderByIdAsc();
        List<Abonament> abonamente = abonamentRepository.findAll();
        if (!validare.poateCreaAbonament(parcare, abonamente)) {
            throw new IllegalStateException("Nu mai sunt locuri libere pentru abonati");
        }

        LocParcare loc = primulLocLiberPentruAbonament(parcare, abonamente);
        BigDecimal pret = calcul.gasesteTarif(parcare, dataInceput).getPretAbonament();

        Abonament abonament = abonamentFactory.creeazaAbonament(idSofer, nrAuto, loc.getId(), reinnoireAutomata,
                dataInceput, pret);
        audit.inregistreazaCreare(abonament, LocalDateTime.now());
        // cascade: odata cu abonamentul se salveaza si prima plata
        return abonamentRepository.save(abonament);
    }

    @Override
    public boolean reinnoieste(Abonament abonamentPrimit, boolean plataReusita, LocalDateTime acum) {
        // citim abonamentul din baza de date, ca modificarile de mai jos sa fie salvate
        Abonament abonament = abonamentRepository.findById(abonamentPrimit.getId()).orElse(null);
        if (abonament == null) {
            throw new IllegalArgumentException("Abonamentul nu exista");
        }

        if (!plataReusita) {
            // abonamentul expira la sfarsitul perioadei curente
            notificari.trimite(TipNotificare.PLATA_ESUATA,
                    "Reinnoirea abonamentului pentru " + abonament.getNrAuto() + " a esuat", acum);
            return false;
        }

        Parcare parcare = parcareRepository.findFirstByOrderByIdAsc();
        BigDecimal pret = calcul.gasesteTarif(parcare, acum.toLocalDate()).getPretAbonament();
        // plata noua se salveaza prin cascade, impreuna cu abonamentul
        PlataAbonament plata = abonamentFactory.creeazaPlataUrmatoare(abonament, pret);
        abonament.adaugaPlata(plata);
        abonament.setStare(StareAbonament.ACTIV);
        audit.inregistreazaModificare(abonament, acum);
        return true;
    }

    @Override
    public Abonament gasesteAbonamentValabil(NumarInmatriculare nrAuto, LocalDate data) {
        for (Abonament abonament : abonamentRepository.findByNrAuto(nrAuto)) {
            if (abonament.esteValabil(data)) {
                return abonament;
            }
        }
        return null;
    }

    @Override
    public void verificaExpirari(LocalDate azi, LocalDateTime acum) {
        for (Abonament abonament : abonamentRepository.findByStare(StareAbonament.ACTIV)) {
            if (!abonament.esteValabil(azi)) {
                if (abonament.isReinnoireAutomata()) {
                    // plata automata cu cardul salvat
                    reinnoieste(abonament, true, acum);
                } else {
                    abonament.setStare(StareAbonament.EXPIRAT);
                    audit.inregistreazaModificare(abonament, acum);
                }
            }
        }
    }

    @Override
    public List<Abonament> getAbonamente() {
        return abonamentRepository.findAll();
    }

    @Override
    public List<Sofer> getSoferi() {
        return soferRepository.findAll();
    }

    private LocParcare primulLocLiberPentruAbonament(Parcare parcare, List<Abonament> abonamente) {
        for (Zona zona : parcare.getZone()) {
            if (zona.getTip() == TipZona.ABONATI) {
                for (LocParcare loc : zona.getLocuri()) {
                    if (validare.locDisponibilPentruAbonament(loc.getId(), abonamente)) {
                        return loc;
                    }
                }
            }
        }
        throw new IllegalStateException("Nu mai sunt locuri libere pentru abonati");
    }
}
