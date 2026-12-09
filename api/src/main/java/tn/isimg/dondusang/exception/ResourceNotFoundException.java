package tn.isimg.dondusang.exception;

/** Ressource demandée inexistante → 404 Not Found. */
public class ResourceNotFoundException extends RuntimeException {

    private final String code;

    public ResourceNotFoundException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
