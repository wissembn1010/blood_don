package tn.isimg.dondusang.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Traduit chaque exception en réponse HTTP cohérente avec un corps JSON {@link ApiError}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 404 : donneur ou don inexistant. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getCode(), ex.getMessage(), req, List.of());
    }

    /** 400 : règle métier violée (âge, délai entre deux dons...). */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessRuleException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getCode(), ex.getMessage(), req, List.of());
    }

    /** 409 : CIN ou email déjà enregistré. */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, ex.getCode(), ex.getMessage(), req, List.of());
    }

    /** 400 : échec de la validation Bean Validation (@NotBlank, @Pattern, @Email...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + " : " + fe.getDefaultMessage())
                .sorted()
                .toList();
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ECHOUEE",
                "Les données envoyées ne respectent pas les règles de validation", req, details);
    }

    /** 400 : corps vide, JSON mal formé, ou valeur non convertible (date, enum...). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        Throwable cause = ex.getCause();
        if (cause instanceof UnrecognizedPropertyException upe) {
            return build(HttpStatus.BAD_REQUEST, "PROPRIETE_INCONNUE",
                    "Propriété inconnue : '" + upe.getPropertyName() + "'", req, List.of());
        }
        if (cause instanceof ValueInstantiationException vie && vie.getCause() != null) {
            return build(HttpStatus.BAD_REQUEST, "VALEUR_INVALIDE", vie.getCause().getMessage(), req, List.of());
        }
        if (cause instanceof InvalidFormatException ife) {
            String champ = ife.getPath().isEmpty() ? "?" : ife.getPath().get(ife.getPath().size() - 1).getFieldName();
            return build(HttpStatus.BAD_REQUEST, "VALEUR_INVALIDE",
                    "Valeur '" + ife.getValue() + "' invalide pour le champ '" + champ + "'", req, List.of());
        }
        String message = (ex.getMessage() != null && ex.getMessage().startsWith("Required request body is missing"))
                ? "Le corps de la requête est vide : un objet JSON est attendu"
                : "Le corps de la requête n'est pas un JSON valide";
        return build(HttpStatus.BAD_REQUEST, "JSON_INVALIDE", message, req, List.of());
    }

    /** 400 : paramètre de chemin ou de requête mal typé (ex. /api/donneurs/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String message = "Valeur '" + ex.getValue() + "' invalide pour le paramètre '" + ex.getName() + "'";
        Throwable root = ex.getMostSpecificCause();
        if (root instanceof IllegalArgumentException && !(root instanceof NumberFormatException)
                && root.getMessage() != null) {
            message = root.getMessage();
        }
        return build(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE", message, req, List.of());
    }

    /** 400 : paramètre de requête obligatoire absent (ex. /api/donneurs/compatibles sans ?receveur=). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "PARAMETRE_MANQUANT",
                "Le paramètre '" + ex.getParameterName() + "' est obligatoire", req, List.of());
    }

    /** 405 : méthode HTTP non supportée sur cette URL. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethod(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "METHODE_NON_AUTORISEE",
                "La méthode " + ex.getMethod() + " n'est pas supportée sur cette ressource", req, List.of());
    }

    /** 415 : Content-Type autre que application/json. */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleMediaType(HttpMediaTypeNotSupportedException ex, HttpServletRequest req) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "TYPE_MEDIA_NON_SUPPORTE",
                "Content-Type '" + ex.getContentType() + "' non supporté : utilisez application/json", req, List.of());
    }

    /** 404 : URL qui ne correspond à aucun endpoint. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "URL_INCONNUE", "Aucun endpoint ne correspond à cette URL", req, List.of());
    }

    /**
     * 406 : le client demande un format que l'API ne produit pas (ex. Accept: text/xml).
     * Aucun corps n'est renvoyé, puisque le seul format disponible (JSON) n'est pas accepté par le client.
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Void> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
    }

    /** 500 : erreur inattendue (le détail technique n'est pas exposé au client). */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest req) {
        log.error("Erreur inattendue sur {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "ERREUR_INTERNE",
                "Une erreur interne est survenue", req, List.of());
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message,
                                           HttpServletRequest req, List<String> details) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(status.value(), code, message, req.getRequestURI(), details));
    }
}
