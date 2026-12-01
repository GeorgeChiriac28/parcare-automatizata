package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

// Entitatea root a agregatului Sofer: persoana care foloseste parcarea.
// Un sofer poate avea mai multe masini, retinute dupa numarul de inmatriculare.
@Entity
public class Sofer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // regula V9: numele si telefonul sunt obligatorii, emailul trebuie sa fie valid
    @NotBlank(message = "Numele soferului este obligatoriu")
    private String nume;

    @NotBlank(message = "Telefonul este obligatoriu")
    private String telefon;

    @Email(message = "Adresa de email nu este valida")
    private String email;

    // masinile soferului se salveaza intr-un tabel separat, sofer_vehicul
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sofer_vehicul", joinColumns = @JoinColumn(name = "id_sofer"))
    @Column(name = "nr_auto")
    @Convert(converter = NumarInmatriculareConverter.class)
    private List<NumarInmatriculare> vehicule = new ArrayList<>();

    public Sofer() {
    }

    public Sofer(String nume, String telefon, String email) {
        this.nume = nume;
        this.telefon = telefon;
        this.email = email;
    }

    public void adaugaVehicul(NumarInmatriculare nrAuto) {
        if (!vehicule.contains(nrAuto)) {
            vehicule.add(nrAuto);
        }
    }

    // verifica daca masina apartine acestui sofer
    public boolean areVehicul(NumarInmatriculare nrAuto) {
        return vehicule.contains(nrAuto);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<NumarInmatriculare> getVehicule() {
        return vehicule;
    }
}
