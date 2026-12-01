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
import ro.parcare.parcare_automatizate.domain.enums.TipZi;

import java.math.BigDecimal;

// Componenta a agregatului Parcare: preturile pentru un tip de zi.
// Folosim BigDecimal pentru bani, ca sa nu apara erori de rotunjire.
@Entity
public class Tarif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Tipul zilei este obligatoriu")
    @Enumerated(EnumType.STRING)
    private TipZi tipZi;

    // regula V4: toate preturile sunt mai mari decat 0
    @NotNull
    @Positive(message = "Pretul pe ora trebuie sa fie mai mare decat 0")
    private BigDecimal pretOra;

    @NotNull
    @Positive(message = "Pretul pe zi trebuie sa fie mai mare decat 0")
    private BigDecimal pretZi;

    @NotNull
    @Positive(message = "Pretul pe saptamana trebuie sa fie mai mare decat 0")
    private BigDecimal pretSaptamana;

    @NotNull
    @Positive(message = "Pretul abonamentului trebuie sa fie mai mare decat 0")
    private BigDecimal pretAbonament;

    @ManyToOne
    @JoinColumn(name = "id_parcare")
    private Parcare parcare;

    public Tarif() {
    }

    public Tarif(TipZi tipZi, BigDecimal pretOra, BigDecimal pretZi,
                 BigDecimal pretSaptamana, BigDecimal pretAbonament) {
        this.tipZi = tipZi;
        this.pretOra = pretOra;
        this.pretZi = pretZi;
        this.pretSaptamana = pretSaptamana;
        this.pretAbonament = pretAbonament;
    }

    public Parcare getParcare() {
        return parcare;
    }

    public void setParcare(Parcare parcare) {
        this.parcare = parcare;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipZi getTipZi() {
        return tipZi;
    }

    public void setTipZi(TipZi tipZi) {
        this.tipZi = tipZi;
    }

    public BigDecimal getPretOra() {
        return pretOra;
    }

    public void setPretOra(BigDecimal pretOra) {
        this.pretOra = pretOra;
    }

    public BigDecimal getPretZi() {
        return pretZi;
    }

    public void setPretZi(BigDecimal pretZi) {
        this.pretZi = pretZi;
    }

    public BigDecimal getPretSaptamana() {
        return pretSaptamana;
    }

    public void setPretSaptamana(BigDecimal pretSaptamana) {
        this.pretSaptamana = pretSaptamana;
    }

    public BigDecimal getPretAbonament() {
        return pretAbonament;
    }

    public void setPretAbonament(BigDecimal pretAbonament) {
        this.pretAbonament = pretAbonament;
    }
}
