package tn.isimg.dondusang.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.isimg.dondusang.dto.StatistiquesResponse;
import tn.isimg.dondusang.service.StatistiqueService;

@RestController
@RequestMapping(value = "/api/statistiques", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Statistiques", description = "Tableau de bord de la campagne")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    public StatistiqueController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping
    @Operation(summary = "Statistiques globales",
            description = "Nombre de donneurs (total, éligibles, par groupe et par statut), nombre de dons et volume collecté.")
    @ApiResponse(responseCode = "200", description = "Statistiques calculées")
    public StatistiquesResponse statistiques() {
        return statistiqueService.calculer();
    }
}
