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
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import ro.parcare.parcare_automatizate.domain.enums.StareSesiune;
import ro.parcare.parcare_automatizate.domain.enums.TipPerioada;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entitatea root a agregatului SesiuneParcare.
// O sesiune incepe cand masina intra si se inchide cand iese.
@Entity
// AuditListener completeaza automat datele de audit (creare / modificare)
// StergereListener nu lasa sa fie sters obiectul cat timp este activ
@EntityListeners({AuditListener.class, StergereListener.class})
public class SesiuneParcare implements Auditabil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Numarul de inmatriculare este obligatoriu")
    @Convert(converter = NumarInmatriculareConverter.class)
    private NumarInmatriculare nrAuto;

    @NotNull(message = "Ora intrarii este obligatorie")
    private LocalDateTime oraIntrare;

    // pana cand este platita parcarea (se completeaza dupa plata)
    private LocalDateTime valabilPana;

    private LocalDateTime oraIesire;

    @Enumerated(EnumType.STRING)
    private TipPerioada tipPerioada;

    @NotNull(message = "Starea sesiunii este obligatorie")
    @Enumerated(EnumType.STRING)
    private StareSesiune stare;

    // locul apartine altui agregat (Parcare), asa ca tinem doar id-ul lui
    private Long idLoc;

    @OneToMany(mappedBy = "sesiune", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<@Valid PlataSesiune> plati = new ArrayList<>();

    // pentru audit
    private LocalDateTime dataCreare;
    private LocalDateTime dataModificare;

    public SesiuneParcare() {
    }

    public SesiuneParcare(NumarInmatriculare nrAuto, LocalDateTime oraIntrare, Long idLoc) {
        this.nrAuto = nrAuto;
        this.oraIntrare = oraIntrare;
        this.idLoc = idLoc;
        this.stare = StareSesiune.ACTIVA;
    }

    public void adaugaPlata(PlataSesiune plata) {
        plata.setSesiune(this);
        plati.add(plata);
    }

    // regula V5: ora iesirii, daca exista, trebuie sa fie dupa ora intrarii
    @AssertTrue(message = "Ora iesirii trebuie sa fie dupa ora intrarii")
    public boolean isOraIesireCorecta() {
        if (oraIesire == null || oraIntrare == null) {
            return true;
        }
        return oraIesire.isAfter(oraIntrare);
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

    public LocalDateTime getOraIntrare() {
        return oraIntrare;
    }

    public void setOraIntrare(LocalDateTime oraIntrare) {
        this.oraIntrare = oraIntrare;
    }

    public LocalDateTime getValabilPana() {
        return valabilPana;
    }

    public void setValabilPana(LocalDateTime valabilPana) {
        this.valabilPana = valabilPana;
    }

    public LocalDateTime getOraIesire() {
        return oraIesire;
    }

    public void setOraIesire(LocalDateTime oraIesire) {
        this.oraIesire = oraIesire;
    }

    public TipPerioada getTipPerioada() {
        return tipPerioada;
    }

    public void setTipPerioada(TipPerioada tipPerioada) {
        this.tipPerioada = tipPerioada;
    }

    public StareSesiune getStare() {
        return stare;
    }

    public void setStare(StareSesiune stare) {
        this.stare = stare;
    }

    public Long getIdLoc() {
        return idLoc;
    }

    public void setIdLoc(Long idLoc) {
        this.idLoc = idLoc;
    }

    public List<PlataSesiune> getPlati() {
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
