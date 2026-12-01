package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ro.parcare.parcare_automatizate.domain.enums.TipZona;

import java.util.ArrayList;
import java.util.List;

// Componenta a agregatului Parcare.
@Entity
public class Zona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Codul zonei este obligatoriu")
    private String cod;

    @NotNull(message = "Tipul zonei este obligatoriu")
    @Enumerated(EnumType.STRING)
    private TipZona tip;

    @Positive(message = "Zona trebuie sa aiba cel putin un loc")
    private int nrLocuri;

    // parcarea din care face parte zona
    @ManyToOne
    @JoinColumn(name = "id_parcare")
    private Parcare parcare;

    @OneToMany(mappedBy = "zona", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<@Valid LocParcare> locuri = new ArrayList<>();

    public Zona() {
    }

    public Zona(String cod, TipZona tip, int nrLocuri) {
        this.cod = cod;
        this.tip = tip;
        this.nrLocuri = nrLocuri;
    }

    public void adaugaLoc(LocParcare loc) {
        loc.setZona(this);
        locuri.add(loc);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCod() {
        return cod;
    }

    public void setCod(String cod) {
        this.cod = cod;
    }

    public TipZona getTip() {
        return tip;
    }

    public void setTip(TipZona tip) {
        this.tip = tip;
    }

    public int getNrLocuri() {
        return nrLocuri;
    }

    public void setNrLocuri(int nrLocuri) {
        this.nrLocuri = nrLocuri;
    }

    public Parcare getParcare() {
        return parcare;
    }

    public void setParcare(Parcare parcare) {
        this.parcare = parcare;
    }

    public List<LocParcare> getLocuri() {
        return locuri;
    }
}
