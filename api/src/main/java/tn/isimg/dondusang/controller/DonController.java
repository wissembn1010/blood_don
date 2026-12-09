package tn.isimg.dondusang.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.isimg.dondusang.dto.DonRequest;
import tn.isimg.dondusang.exception.ApiError;
import tn.isimg.dondusang.model.Don;
import tn.isimg.dondusang.service.DonService;

import java.net.URI;
import java.util.List;

/** Ressource secondaire /api/dons : enregistrement des dons effectués lors des collectes. */
@RestController
@RequestMapping(value = "/api/dons", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Dons", description = "Enregistrement des dons de sang (avec contrôle d'éligibilité)")
public class DonController {

    private final DonService donService;

    public DonController(DonService donService) {
        this.donService = donService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les dons")
    @ApiResponse(responseCode = "200", description = "Liste des dons")
    public List<Don> lister() {
        return donService.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un don")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Don trouvé"),
            @ApiResponse(responseCode = "404", description = "Don inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public Don consulter(@PathVariable Long id) {
        return donService.consulter(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Enregistrer un don",
            description = "Vérifie l'existence du donneur, son âge et le délai depuis son dernier don, " +
                    "puis met à jour sa date de dernier don. Rôle ADMIN requis.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Don enregistré"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou donneur non éligible",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Donneur inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Don> enregistrer(@Valid @RequestBody DonRequest request) {
        Don don = donService.enregistrer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(don.getId()).toUri();
        return ResponseEntity.created(location).body(don);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler un don", description = "Supprime un don saisi par erreur. Rôle ADMIN requis.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Don supprimé"),
            @ApiResponse(responseCode = "404", description = "Don inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        donService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
