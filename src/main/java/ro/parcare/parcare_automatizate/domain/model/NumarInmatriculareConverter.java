package ro.parcare.parcare_automatizate.domain.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Spune bazei de date cum se salveaza value object-ul NumarInmatriculare:
// ca text simplu, de exemplu "IS 12 ABC", si cum se reface obiectul la citire.
@Converter
public class NumarInmatriculareConverter implements AttributeConverter<NumarInmatriculare, String> {

    @Override
    public String convertToDatabaseColumn(NumarInmatriculare numar) {
        if (numar == null) {
            return null;
        }
        return numar.getValoare();
    }

    @Override
    public NumarInmatriculare convertToEntityAttribute(String valoare) {
        if (valoare == null) {
            return null;
        }
        return new NumarInmatriculare(valoare);
    }
}
