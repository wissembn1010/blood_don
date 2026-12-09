package tn.isimg.dondusang.exception;

/** Doublon (CIN ou email déjà utilisé) → 409 Conflict. */
public class ConflictException extends RuntimeException {

    private final String code;

    public ConflictException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
