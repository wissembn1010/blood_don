package tn.isimg.dondusang.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Résultat du contrôle d'éligibilité d'un donneur")
public record EligibiliteResponse(
        Long donneurId,
        String nomComplet,
        boolean eligible,
        LocalDate prochaineDateDon,
        long joursRestants,
        String motif
) {
}
