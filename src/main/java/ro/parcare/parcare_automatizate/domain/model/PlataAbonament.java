package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import ro.parcare.parcare_automatizate.domain.enums.StarePlata;

import java.math.BigDecimal;
import java.time.LocalDate;

// Componenta a agregatului Abonament: plata pentru o luna de abonament.
@Entity
@DiscriminatorValue("ABONAMENT")
public class PlataAbonament extends Plata {

    @NotNull(message = "Data de inceput este obligatorie")
    private LocalDate dataInceput;

    @NotNull(message = "Data de sfarsit este obligatorie")
    private LocalDate dataSfarsit;

    // abonamentul caruia ii apartine plata
    @ManyToOne
    @JoinColumn(name = "id_abonament")
    private Abonament abonament;

    public PlataAbonament() {
    }

    // plata se face la inceputul perioadei
    public PlataAbonament(LocalDate dataInceput, LocalDate dataSfarsit, BigDecimal suma, StarePlata stare) {
        super(suma, stare, dataInceput.atStartOfDay());
        this.dataInceput = dataInceput;
        this.dataSfarsit = dataSfarsit;
    }

    // regula V7: perioada dureaza cel mult o luna si se termina dupa ce incepe
    @AssertTrue(message = "Perioada trebuie sa dureze cel mult o luna")
    public boolean isDurataCorecta() {
        if (dataInceput == null || dataSfarsit == null) {
            return true;
        }
        boolean dupaInceput = dataSfarsit.isAfter(dataInceput);
        boolean celMultOLuna = !dataSfarsit.isAfter(dataInceput.plusMonths(1));
        return dupaInceput && celMultOLuna;
    }

    // verifica daca o data se afla in aceasta perioada (inclusiv capetele)
    public boolean contineData(LocalDate data) {
        return !data.isBefore(dataInceput) && !data.isAfter(dataSfarsit);
    }

    public LocalDate getDataInceput() {
        return dataInceput;
    }

    public void setDataInceput(LocalDate dataInceput) {
        this.dataInceput = dataInceput;
    }

    public LocalDate getDataSfarsit() {
        return dataSfarsit;
    }

    public void setDataSfarsit(LocalDate dataSfarsit) {
        this.dataSfarsit = dataSfarsit;
    }

    public Abonament getAbonament() {
        return abonament;
    }

    public void setAbonament(Abonament abonament) {
        this.abonament = abonament;
    }
}
