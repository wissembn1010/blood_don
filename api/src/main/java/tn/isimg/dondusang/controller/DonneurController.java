package tn.isimg.dondusang.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.isimg.dondusang.dto.DonneurRequest;
import tn.isimg.dondusang.dto.DonneurResponse;
import tn.isimg.dondusang.dto.EligibiliteResponse;
import tn.isimg.dondusang.exception.ApiError;
import tn.isimg.dondusang.model.Don;
import tn.isimg.dondusang.model.GroupeSanguin;
import tn.isimg.dondusang.model.Statut;
import tn.isimg.dondusang.service.DonService;
import tn.isimg.dondusang.service.DonneurService;

import java.net.URI;
import java.util.List;

/**
 * Couche controller : expose la ressource principale /api/donneurs (CRUD + opérations métier).
 */
@RestController
@RequestMapping(value = "/api/donneurs", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Donneurs", description = "Gestion des donneurs de sang de l'ISIMG (ressource principale)")
public class DonneurController {

    private final DonneurService donneurService;
    private final DonService donService;

    public DonneurController(DonneurService donneurService, DonService donService) {
        this.donneurService = donneurService;
        this.donService = donService;
    }

    @GetMapping
    @Operation(summary = "Lister les donneurs",
            description = "Retourne tous les donneurs. Filtres facultatifs : groupe sanguin, statut, éligibilité.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des donneurs",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = DonneurResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Paramètre de filtre invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content)
    })
    public List<DonneurResponse> lister(
            @Parameter(description = "Groupe sanguin (A+, O-, ... ; encoder '+' en %2B dans l'URL)", example = "O-")
            @RequestParam(required = false) GroupeSanguin groupe,
            @Parameter(description = "ETUDIANT, ENSEIGNANT ou PERSONNEL")
            @RequestParam(required = false) Statut statut,
            @Parameter(description = "true = uniquement les donneurs pouvant donner aujourd'hui")
            @RequestParam(required = false) Boolean eligible) {
        return donneurService.lister(groupe, statut, eligible);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un donneur", description = "Retourne le donneur correspondant à l'identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Donneur trouvé"),
            @ApiResponse(responseCode = "400", description = "Identifiant mal formé",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
            @ApiResponse(responseCode = "404", description = "Donneur inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public DonneurResponse consulter(@PathVariable Long id) {
        return donneurService.consulter(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Inscrire un donneur",
            description = "Crée un donneur ; l'identifiant est attribué par le serveur. Rôle ADMIN requis.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Donneur créé (en-tête Location renseigné)"),
            @ApiResponse(responseCode = "400", description = "Corps vide, JSON mal formé ou données invalides",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "CIN ou email déjà utilisé",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<DonneurResponse> creer(@Valid @RequestBody DonneurRequest request) {
        DonneurResponse cree = donneurService.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Modifier un donneur",
            description = "Remplace toutes les informations d'un donneur existant. Rôle ADMIN requis.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Donneur mis à jour"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Donneur inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "CIN ou email déjà utilisé par un autre donneur",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public DonneurResponse modifier(@PathVariable Long id, @Valid @RequestBody DonneurRequest request) {
        return donneurService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un donneur",
            description = "Supprime le donneur et son historique de dons. Rôle ADMIN requis.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Donneur supprimé (pas de corps)"),
            @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Donneur inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        donneurService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eligibilite")
    @Operation(summary = "Vérifier l'éligibilité d'un donneur",
            description = "Indique si le donneur peut donner aujourd'hui (âge 18-65 ans, délai de 90 jours " +
                    "pour un homme / 120 jours pour une femme depuis le dernier don).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Résultat du contrôle"),
            @ApiResponse(responseCode = "404", description = "Donneur inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EligibiliteResponse eligibilite(@PathVariable Long id) {
        return donneurService.eligibilite(id);
    }

    @GetMapping("/{id}/dons")
    @Operation(summary = "Historique des dons d'un donneur", description = "Du plus récent au plus ancien.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historique",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Don.class)))),
            @ApiResponse(responseCode = "404", description = "Donneur inexistant",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<Don> historique(@PathVariable Long id) {
        return donService.historique(id);
    }

    @GetMapping("/compatibles")
    @Operation(summary = "Recherche d'urgence : donneurs compatibles",
            description = "Donneurs éligibles aujourd'hui dont le sang est compatible avec le groupe du receveur. " +
                    "Les donneurs du même groupe apparaissent en premier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Donneurs compatibles",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = DonneurResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Groupe sanguin inconnu",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<DonneurResponse> compatibles(
            @Parameter(description = "Groupe sanguin du receveur", example = "AB+", required = true)
            @RequestParam GroupeSanguin receveur) {
        return donneurService.compatibles(receveur);
    }
}
