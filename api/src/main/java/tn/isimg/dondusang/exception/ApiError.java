package tn.isimg.dondusang.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Objet JSON d'erreur structuré, renvoyé pour toutes les erreurs fonctionnelles et techniques.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(description = "Erreur structurée")
public record ApiError(
        @Schema(example = "2026-12-09T10:15:30") LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "DONNEUR_INTROUVABLE") String code,
        @Schema(example = "Aucun donneur avec l'identifiant 99") String message,
        @Schema(example = "/api/donneurs/99") String path,
        List<String> details
) {
    public static ApiError of(int status, String code, String message, String path, List<String> details) {
        return new ApiError(LocalDateTime.now().withNano(0), status, code, message, path, details);
    }

    public static ApiError of(int status, String code, String message, String path) {
        return of(status, code, message, path, List.of());
    }
}
