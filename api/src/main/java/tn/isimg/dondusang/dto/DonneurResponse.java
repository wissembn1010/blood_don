package tn.isimg.dondusang.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import tn.isimg.dondusang.model.GroupeSanguin;
import tn.isimg.dondusang.model.Sexe;
import tn.isimg.dondusang.model.Statut;

import java.time.LocalDate;

/** Représentation JSON d'un donneur, enrichie des informations d'éligibilité calculées. */
@Schema(description = "Donneur de sang avec son éligibilité calculée")
public record DonneurResponse(
        @Schema(example = "1") Long id,
        String nom,
        String prenom,
        String cin,
        String email,
        String telephone,
        GroupeSanguin groupeSanguin,
        Sexe sexe,
        LocalDate dateNaissance,
        @Schema(example = "23") int age,
        Statut statut,
        String niveau,
        LocalDate dateDernierDon,
        LocalDate dateInscription,
        @Schema(description = "Le donneur peut-il donner aujourd'hui ?") boolean eligible,
        @Schema(description = "Première date à laquelle le donneur pourra donner") LocalDate prochaineDateDon
) {
}
