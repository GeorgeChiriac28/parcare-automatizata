package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ro.parcare.parcare_automatizate.domain.enums.StareLoc;
import ro.parcare.parcare_automatizate.domain.enums.TipLoc;

// Componenta a agregatului Parcare (se afla intr-o zona).
@Entity
public class LocParcare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // regula V3: numarul trebuie sa fie unic in parcare (se verifica in serviciul de validare)
    @Positive(message = "Numarul locului trebuie sa fie mai mare decat 0")
    private int numar;

    @NotNull(message = "Tipul locului este obligatoriu")
    @Enumerated(EnumType.STRING)
    private TipLoc tip;

    @NotNull(message = "Starea locului este obligatorie")
    @Enumerated(EnumType.STRING)
    private StareLoc stare;

    // zona in care se afla locul
    @ManyToOne
    @JoinColumn(name = "id_zona")
    private Zona zona;

    public LocParcare() {
    }

    public LocParcare(int numar, TipLoc tip) {
        this.numar = numar;
        this.tip = tip;
        this.stare = StareLoc.LIBER;
    }

    public Zona getZona() {
        return zona;
    }

    public void setZona(Zona zona) {
        this.zona = zona;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumar() {
        return numar;
    }

    public void setNumar(int numar) {
        this.numar = numar;
    }

    public TipLoc getTip() {
        return tip;
    }

    public void setTip(TipLoc tip) {
        this.tip = tip;
    }

    public StareLoc getStare() {
        return stare;
    }

    public void setStare(StareLoc stare) {
        this.stare = stare;
    }
}
