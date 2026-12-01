package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Clasa de baza pentru plati. Are doua subclase:
// PlataSesiune (plata unui sofer ocazional) si PlataAbonament (plata unei luni de abonament).
// Toate platile se salveaza in acelasi tabel; coloana tip_plata spune ce fel de plata este.
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tip_plata")
public abstract class Plata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // regula V6: suma este mai mare decat 0
    @NotNull
    @Positive(message = "Suma trebuie sa fie mai mare decat 0")
    private BigDecimal suma;

    @NotNull(message = "Starea platii este obligatorie")
    @Enumerated(EnumType.STRING)
    private StarePlata stare;

    @NotNull(message = "Data platii este obligatorie")
    private LocalDateTime data;

    public Plata() {
    }

    public Plata(BigDecimal suma, StarePlata stare, LocalDateTime data) {
        this.suma = suma;
        this.stare = stare;
        this.data = data;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getSuma() {
        return suma;
    }

    public void setSuma(BigDecimal suma) {
        this.suma = suma;
    }

    public StarePlata getStare() {
        return stare;
    }

    public void setStare(StarePlata stare) {
        this.stare = stare;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }
}
