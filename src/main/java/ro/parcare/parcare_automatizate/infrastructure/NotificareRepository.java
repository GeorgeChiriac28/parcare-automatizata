package ro.parcare.parcare_automatizate.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.parcare.parcare_automatizate.domain.enums.TipNotificare;
import ro.parcare.parcare_automatizate.domain.model.Notificare;

import java.util.List;

// Repository pentru agregatul Notificare.
public interface NotificareRepository extends JpaRepository<Notificare, Long> {

    List<Notificare> findByRezolvataFalse();

    List<Notificare> findByTip(TipNotificare tip);
}
