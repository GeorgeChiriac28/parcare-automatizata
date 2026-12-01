package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// Entitatea root a agregatului Vehicul.
// Retine vehiculele care au card pentru persoane cu dizabilitati.
@Entity
public class Vehicul {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Numarul de inmatriculare este obligatoriu")
    @Convert(converter = NumarInmatriculareConverter.class)
    private NumarInmatriculare nrAuto;

    // pana cand este valabil cardul (poate lipsi)
    private LocalDate cardDizabilitatiPana;

    public Vehicul() {
    }

    public Vehicul(NumarInmatriculare nrAuto, LocalDate cardDizabilitatiPana) {
        this.nrAuto = nrAuto;
        this.cardDizabilitatiPana = cardDizabilitatiPana;
    }

    // folosit la regula A2
    public boolean areCardValabil(LocalDate data) {
        if (cardDizabilitatiPana == null) {
            return false;
        }
        return !data.isAfter(cardDizabilitatiPana);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NumarInmatriculare getNrAuto() {
        return nrAuto;
    }

    public void setNrAuto(NumarInmatriculare nrAuto) {
        this.nrAuto = nrAuto;
    }

    public LocalDate getCardDizabilitatiPana() {
        return cardDizabilitatiPana;
    }

    public void setCardDizabilitatiPana(LocalDate cardDizabilitatiPana) {
        this.cardDizabilitatiPana = cardDizabilitatiPana;
    }
}
