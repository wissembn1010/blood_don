package tn.isimg.dondusang.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Tableau de bord de la campagne de don du sang")
public record StatistiquesResponse(
        long totalDonneurs,
        long donneursEligibles,
        long totalDons,
        long volumeTotalMl,
        Map<String, Long> donneursParGroupe,
        Map<String, Long> donneursParStatut
) {
}
