package ro.parcare.parcare_automatizate.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.CanalPlata;
import ro.parcare.parcare_automatizate.domain.enums.MetodaPlata;
import ro.parcare.parcare_automatizate.domain.enums.StareLoc;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.enums.TipPerioada;
import ro.parcare.parcare_automatizate.domain.enums.TipZona;
import ro.parcare.parcare_automatizate.domain.factory.SesiuneFactory;
import ro.parcare.parcare_automatizate.domain.model.Abonament;
import ro.parcare.parcare_automatizate.domain.model.LocParcare;
import ro.parcare.parcare_automatizate.domain.model.NumarInmatriculare;
import ro.parcare.parcare_automatizate.domain.model.Parcare;
import ro.parcare.parcare_automatizate.domain.model.Plata;
import ro.parcare.parcare_automatizate.domain.model.PlataSesiune;
import ro.parcare.parcare_automatizate.domain.model.SesiuneParcare;
import ro.parcare.parcare_automatizate.domain.model.Tarif;
import ro.parcare.parcare_automatizate.domain.model.Vehicul;
import ro.parcare.parcare_automatizate.domain.model.Zona;
import ro.parcare.parcare_automatizate.domain.services.AuditService;
import ro.parcare.parcare_automatizate.domain.services.CalculService;
import ro.parcare.parcare_automatizate.domain.services.ValidareService;
import ro.parcare.parcare_automatizate.infrastructure.ParcareRepository;
import ro.parcare.parcare_automatizate.infrastructure.SesiuneParcareRepository;
import ro.parcare.parcare_automatizate.infrastructure.VehiculRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// @Transactional: fiecare metoda lucreaza intr-o tranzactie cu baza de date.
// Obiectele citite prin repository sunt urmarite de JPA: daca le modificam (de exemplu
// starea unui loc), modificarile se salveaza singure. Apelam save() doar pentru obiecte noi.
@Service
@Transactional
public class ParcareWorkflowServiceImpl implements ParcareWorkflowService {

    private final ParcareRepository parcareRepository;
    private final SesiuneParcareRepository sesiuneRepository;
    private final VehiculRepository vehiculRepository;
    private final SesiuneFactory sesiuneFactory;
    private final CalculService calcul;
    private final ValidareService validare;
    private final AbonamentWorkflowService abonamente;
    private final NotificareService notificari;
    private final AuditService audit;

    public ParcareWorkflowServiceImpl(ParcareRepository parcareRepository,
                                      SesiuneParcareRepository sesiuneRepository,
                                      VehiculRepository vehiculRepository, SesiuneFactory sesiuneFactory,
                                      CalculService calcul, ValidareService validare,
                                      AbonamentWorkflowService abonamente,
                                      NotificareService notificari, AuditService audit) {
        this.parcareRepository = parcareRepository;
        this.sesiuneRepository = sesiuneRepository;
        this.vehiculRepository = vehiculRepository;
        this.sesiuneFactory = sesiuneFactory;
        this.calcul = calcul;
        this.validare = validare;
        this.abonamente = abonamente;
        this.notificari = notificari;
        this.audit = audit;
    }

    @Override
    public void inregistreazaVehicul(Vehicul vehicul) {
        vehiculRepository.save(vehicul);
    }

    @Override
    public SesiuneParcare intrare(NumarInmatriculare nrAuto, LocalDateTime ora) {
        // regula A4
        List<SesiuneParcare> sesiuniActive = sesiuneRepository.findByStare(StareSesiune.ACTIVA);
        if (validare.areSesiuneActiva(nrAuto, sesiuniActive)) {
            throw new IllegalStateException("Vehiculul " + nrAuto + " este deja in parcare");
        }

        Parcare parcare = parcareRepository.findFirstByOrderByIdAsc();
        LocalDate data = ora.toLocalDate();
        LocParcare loc;

        Abonament abonament = abonamente.gasesteAbonamentValabil(nrAuto, data);
        if (abonament != null) {
            // abonatul intra pe locul lui rezervat
            loc = parcare.gasesteLoc(abonament.getIdLoc());
        } else {
            // regula A1
            Vehicul vehicul = vehiculRepository.findByNrAuto(nrAuto);
            if (!validare.existaLocLiberOcazional(parcare, vehicul, data)) {
                throw new IllegalStateException("Nu mai sunt locuri libere");
            }
            loc = primulLocLiberOcazional(parcare, vehicul, data);
        }

        SesiuneParcare sesiune = sesiuneFactory.creeazaSesiune(nrAuto, ora, loc.getId());
        loc.setStare(StareLoc.OCUPAT);
        audit.inregistreazaCreare(sesiune, ora);
        // sesiunea e noua, deci o salvam
        return sesiuneRepository.save(sesiune);
    }

    @Override
    public BigDecimal sumaDePlata(NumarInmatriculare nrAuto, TipPerioada tipPerioada, LocalDateTime acum) {
        SesiuneParcare sesiune = sesiuneActivaObligatorie(nrAuto);
        Parcare parcare = parcareRepository.findFirstByOrderByIdAsc();
        Tarif tarif = calcul.gasesteTarif(parcare, sesiune.getOraIntrare().toLocalDate());

        LocalDateTime inceput = inceputPerioadaNoua(sesiune);
        BigDecimal suma = calcul.sumaPentruPerioada(tarif, tipPerioada, inceput, acum);

        // a depasit perioada platita + 15 minute: se adauga taxa de intarziere (C4)
        if (sesiune.getValabilPana() != null && !validare.poateIesiFaraTaxa(sesiune, acum)) {
            suma = suma.add(calcul.taxaIntarziere(tarif, sesiune.getTipPerioada()));
        }
        return suma;
    }

    @Override
    public Plata plateste(NumarInmatriculare nrAuto, TipPerioada tipPerioada, MetodaPlata metoda,
                          CanalPlata canal, boolean plataReusita, LocalDateTime acum) {
        SesiuneParcare sesiune = sesiuneActivaObligatorie(nrAuto);
        BigDecimal suma = sumaDePlata(nrAuto, tipPerioada, acum);

        StarePlata stare = StarePlata.ESUATA;
        if (plataReusita) {
            stare = StarePlata.REUSITA;
        }
        PlataSesiune plata = new PlataSesiune(suma, metoda, canal, stare, acum);
        // plata se salveaza prin cascade, impreuna cu sesiunea
        sesiune.adaugaPlata(plata);

        // regula A6: doar o plata reusita prelungeste perioada
        if (validare.plataPrelungestePerioada(plata)) {
            LocalDateTime inceput = inceputPerioadaNoua(sesiune);
            sesiune.setValabilPana(calcul.valabilPana(tipPerioada, inceput, acum));
            sesiune.setTipPerioada(tipPerioada);
        } else {
            notificari.trimite(TipNotificare.PLATA_ESUATA, "Plata esuata pentru vehiculul " + nrAuto, acum);
        }

        audit.inregistreazaModificare(sesiune, acum);
        return plata;
    }

    @Override
    public boolean iesire(NumarInmatriculare nrAuto, LocalDateTime ora) {
        SesiuneParcare sesiune = sesiuneActivaObligatorie(nrAuto);

        Abonament abonament = abonamente.gasesteAbonamentValabil(nrAuto, ora.toLocalDate());
        // regula A5: fara abonament, trebuie sa fie in perioada platita + 15 minute
        if (abonament == null && !validare.poateIesiFaraTaxa(sesiune, ora)) {
            return false;
        }

        sesiune.setOraIesire(ora);
        sesiune.setStare(StareSesiune.INCHISA);
        Parcare parcare = parcareRepository.findFirstByOrderByIdAsc();
        LocParcare loc = parcare.gasesteLoc(sesiune.getIdLoc());
        if (loc != null) {
            loc.setStare(StareLoc.LIBER);
        }
        audit.inregistreazaModificare(sesiune, ora);
        return true;
    }

    @Override
    public int locuriLibere(TipZona tipZona) {
        Parcare parcare = parcareRepository.findFirstByOrderByIdAsc();
        return parcare.locuriLibere(tipZona);
    }

    @Override
    public SesiuneParcare gasesteSesiuneActiva(NumarInmatriculare nrAuto) {
        return sesiuneRepository.findByNrAutoAndStare(nrAuto, StareSesiune.ACTIVA);
    }

    @Override
    public List<SesiuneParcare> getSesiuni() {
        return sesiuneRepository.findAll();
    }

    private SesiuneParcare sesiuneActivaObligatorie(NumarInmatriculare nrAuto) {
        SesiuneParcare sesiune = gasesteSesiuneActiva(nrAuto);
        if (sesiune == null) {
            throw new IllegalStateException("Vehiculul " + nrAuto + " nu este in parcare");
        }
        return sesiune;
    }

    // o plata noua incepe de unde s-a terminat cea veche (sau de la intrare)
    private LocalDateTime inceputPerioadaNoua(SesiuneParcare sesiune) {
        if (sesiune.getValabilPana() == null) {
            return sesiune.getOraIntrare();
        }
        return sesiune.getValabilPana();
    }

    private LocParcare primulLocLiberOcazional(Parcare parcare, Vehicul vehicul, LocalDate data) {
        for (Zona zona : parcare.getZone()) {
            if (zona.getTip() == TipZona.OCAZIONALI) {
                for (LocParcare loc : zona.getLocuri()) {
                    if (validare.poateOcupaLoc(loc, vehicul, data)) {
                        return loc;
                    }
                }
            }
        }
        throw new IllegalStateException("Nu mai sunt locuri libere");
    }
}
