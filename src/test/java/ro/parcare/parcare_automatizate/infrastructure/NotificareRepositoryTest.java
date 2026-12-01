package ro.parcare.parcare_automatizate.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.model.Notificare;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class NotificareRepositoryTest {

    @Autowired
    private NotificareRepository notificareRepository;

    @Test
    void notificarileNerezolvateSiDupaTip() {
        LocalDateTime acum = LocalDateTime.of(2026, 11, 9, 10, 0);
        Notificare murdarie = new Notificare(TipNotificare.MURDARIE, "Murdarie peste prag", acum);
        Notificare plata = new Notificare(TipNotificare.PLATA_ESUATA, "Plata esuata", acum);
        plata.setRezolvata(true);
        notificareRepository.save(murdarie);
        notificareRepository.save(plata);

        assertEquals(1, notificareRepository.findByRezolvataFalse().size());
        assertEquals(1, notificareRepository.findByTip(TipNotificare.PLATA_ESUATA).size());
    }
}
