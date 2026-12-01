package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;

// Listener JPA pentru regula de audit.
// JPA il apeleaza singur pentru entitatile marcate cu @EntityListeners(AuditListener.class):
// - @PrePersist: chiar inainte ca entitatea noua sa fie salvata prima data
// - @PreUpdate: chiar inainte ca modificarile unei entitati sa fie scrise in baza de date
public class AuditListener {

    @PrePersist
    public void inainteDeSalvare(Object entitate) {
        Auditabil auditabil = (Auditabil) entitate;
        LocalDateTime acum = LocalDateTime.now();
        auditabil.setDataCreare(acum);
        auditabil.setDataModificare(acum);
    }

    @PreUpdate
    public void inainteDeModificare(Object entitate) {
        Auditabil auditabil = (Auditabil) entitate;
        auditabil.setDataModificare(LocalDateTime.now());
    }
}
