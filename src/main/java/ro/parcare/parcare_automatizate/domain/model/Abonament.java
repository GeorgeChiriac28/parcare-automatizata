package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ro.parcare.parcare_automatizate.domain.enums.StareAbonament;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entitatea root a agregatului Abonament.
// Fiecare luna platita este o PlataAbonament.
@Entity
// AuditListener completeaza automat datele de audit (creare / modificare)
// StergereListener nu lasa sa fie sters obiectul cat timp este activ
@EntityListeners({AuditListener.class, StergereListener.class})
public class Abonament implements Auditabil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // soferul caruia ii apartine abonamentul; este alt agregat, asa ca tinem doar id-ul
    @NotNull(message = "Abonamentul trebuie sa apartina unui sofer")
    private Long idSofer;

    @NotNull(message = "Numarul de inmatriculare este obligatoriu")
    @Convert(converter = NumarInmatriculareConverter.class)
    private NumarInmatriculare nrAuto;

    // locul rezervat; apartine agregatului Parcare, asa ca tinem doar id-ul
    @NotNull(message = "Abonamentul trebuie sa aiba un loc rezervat")
    private Long idLoc;

    private boolean reinnoireAutomata;

    @NotNull(message = "Starea abonamentului este obligatorie")
    @Enumerated(EnumType.STRING)
    private StareAbonament stare;

    // fiecare luna platita este o PlataAbonament
    @OneToMany(mappedBy = "abonament", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<@Valid PlataAbonament> plati = new ArrayList<>();

    // pentru audit
    private LocalDateTime dataCreare;
    private LocalDateTime dataModificare;

    public Abonament() {
    }

    public Abonament(Long idSofer, NumarInmatriculare nrAuto, Long idLoc, boolean reinnoireAutomata) {
        this.idSofer = idSofer;
        this.nrAuto = nrAuto;
        this.idLoc = idLoc;
        this.reinnoireAutomata = reinnoireAutomata;
        this.stare = StareAbonament.ACTIV;
    }

    public void adaugaPlata(PlataAbonament plata) {
        plata.setAbonament(this);
        plati.add(plata);
    }

    // abonamentul este valabil la o data daca e activ si are o perioada platita care contine data
    public boolean esteValabil(LocalDate data) {
        if (stare != StareAbonament.ACTIV) {
            return false;
        }
        for (PlataAbonament plata : plati) {
            if (plata.getStare() == StarePlata.REUSITA && plata.contineData(data)) {
                return true;
            }
        }
        return false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdSofer() {
        return idSofer;
    }

    public void setIdSofer(Long idSofer) {
        this.idSofer = idSofer;
    }

    public NumarInmatriculare getNrAuto() {
        return nrAuto;
    }

    public void setNrAuto(NumarInmatriculare nrAuto) {
        this.nrAuto = nrAuto;
    }

    public Long getIdLoc() {
        return idLoc;
    }

    public void setIdLoc(Long idLoc) {
        this.idLoc = idLoc;
    }

    public boolean isReinnoireAutomata() {
        return reinnoireAutomata;
    }

    public void setReinnoireAutomata(boolean reinnoireAutomata) {
        this.reinnoireAutomata = reinnoireAutomata;
    }

    public StareAbonament getStare() {
        return stare;
    }

    public void setStare(StareAbonament stare) {
        this.stare = stare;
    }

    public List<PlataAbonament> getPlati() {
        return plati;
    }

    public LocalDateTime getDataCreare() {
        return dataCreare;
    }

    @Override
    public void setDataCreare(LocalDateTime dataCreare) {
        this.dataCreare = dataCreare;
    }

    public LocalDateTime getDataModificare() {
        return dataModificare;
    }

    @Override
    public void setDataModificare(LocalDateTime dataModificare) {
        this.dataModificare = dataModificare;
    }
}
