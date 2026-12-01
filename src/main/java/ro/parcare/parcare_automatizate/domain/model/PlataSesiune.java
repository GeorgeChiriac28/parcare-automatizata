package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import ro.parcare.parcare_automatizate.domain.enums.CanalPlata;
import ro.parcare.parcare_automatizate.domain.enums.MetodaPlata;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Componenta a agregatului SesiuneParcare: plata facuta de un sofer ocazional.
@Entity
@DiscriminatorValue("SESIUNE")
public class PlataSesiune extends Plata {

    @NotNull(message = "Metoda de plata este obligatorie")
    @Enumerated(EnumType.STRING)
    private MetodaPlata metoda;

    @NotNull(message = "Canalul de plata este obligatoriu")
    @Enumerated(EnumType.STRING)
    private CanalPlata canal;

    // sesiunea careia ii apartine plata
    @ManyToOne
    @JoinColumn(name = "id_sesiune")
    private SesiuneParcare sesiune;

    public PlataSesiune() {
    }

    public PlataSesiune(BigDecimal suma, MetodaPlata metoda, CanalPlata canal, StarePlata stare, LocalDateTime data) {
        super(suma, stare, data);
        this.metoda = metoda;
        this.canal = canal;
    }

    public MetodaPlata getMetoda() {
        return metoda;
    }

    public void setMetoda(MetodaPlata metoda) {
        this.metoda = metoda;
    }

    public CanalPlata getCanal() {
        return canal;
    }

    public void setCanal(CanalPlata canal) {
        this.canal = canal;
    }

    public SesiuneParcare getSesiune() {
        return sesiune;
    }

    public void setSesiune(SesiuneParcare sesiune) {
        this.sesiune = sesiune;
    }
}
