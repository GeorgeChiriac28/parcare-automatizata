package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// Componenta a agregatului Parcare: o zi cu tarif de eveniment (festival, concert etc.).
@Entity
public class ZiSpeciala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Data este obligatorie")
    private LocalDate data;

    @NotBlank(message = "Denumirea evenimentului este obligatorie")
    private String denumire;

    @ManyToOne
    @JoinColumn(name = "id_parcare")
    private Parcare parcare;

    public ZiSpeciala() {
    }

    public ZiSpeciala(LocalDate data, String denumire) {
        this.data = data;
        this.denumire = denumire;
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

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }
}
