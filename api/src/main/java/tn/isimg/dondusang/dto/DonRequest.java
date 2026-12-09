package tn.isimg.dondusang.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Enregistrement d'un don de sang")
public record DonRequest(

        @Schema(example = "1")
        @NotNull(message = "L'identifiant du donneur est obligatoire")
        Long donneurId,

        @Schema(example = "2026-12-09")
        @NotNull(message = "La date du don est obligatoire")
        @PastOrPresent(message = "La date du don ne peut pas être dans le futur")
        LocalDate dateDon,

        @Schema(example = "450", description = "Volume prélevé en mL (250 à 500)")
        @NotNull(message = "Le volume est obligatoire")
        @Min(value = 250, message = "Le volume minimal est de 250 mL")
        @Max(value = 500, message = "Le volume maximal est de 500 mL")
        Integer volumeMl,

        @Schema(example = "Collecte ISIMG - Hall principal")
        @NotBlank(message = "Le lieu du don est obligatoire")
        @Size(max = 100, message = "Le lieu ne doit pas dépasser 100 caractères")
        String lieu,

        @Schema(example = "RAS")
        @Size(max = 255, message = "La remarque ne doit pas dépasser 255 caractères")
        String remarque
) {
}
