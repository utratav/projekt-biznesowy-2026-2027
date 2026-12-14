package pl.wawel.wycieczki.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Dane wejsciowe do utworzenia dodatku.
 */
public class AddonWriteRequest {

    @NotBlank(message = "Kod dodatku jest wymagany")
    private String code;

    @NotBlank(message = "Nazwa dodatku jest wymagana")
    private String name;

    @NotBlank(message = "Opis dodatku jest wymagany")
    private String description;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
