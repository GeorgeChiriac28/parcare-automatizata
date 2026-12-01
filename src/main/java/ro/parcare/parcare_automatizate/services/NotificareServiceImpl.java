package ro.parcare.parcare_automatizate.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.model.Notificare;
import ro.parcare.parcare_automatizate.infrastructure.NotificareRepository;

import java.time.LocalDateTime;
import java.util.List;

// @Transactional: fiecare metoda lucreaza intr-o tranzactie cu baza de date
@Service
@Transactional
public class NotificareServiceImpl implements NotificareService {

    private final NotificareRepository notificareRepository;

    public NotificareServiceImpl(NotificareRepository notificareRepository) {
        this.notificareRepository = notificareRepository;
    }

    @Override
    public Notificare trimite(TipNotificare tip, String mesaj, LocalDateTime data) {
        Notificare notificare = new Notificare(tip, mesaj, data);
        // notificarea e noua, deci o salvam (baza de date ii da id-ul)
        return notificareRepository.save(notificare);
    }

    @Override
    public List<Notificare> getNotificari() {
        return notificareRepository.findAll();
    }

    @Override
    public List<Notificare> nerezolvate() {
        return notificareRepository.findByRezolvataFalse();
    }

    @Override
    public void marcheazaRezolvata(Long idNotificare) {
        Notificare notificare = notificareRepository.findById(idNotificare).orElse(null);
        if (notificare != null) {
            // obiectul citit din baza de date e urmarit de JPA,
            // asa ca modificarea se salveaza singura la sfarsitul tranzactiei
            notificare.setRezolvata(true);
        }
    }
}
