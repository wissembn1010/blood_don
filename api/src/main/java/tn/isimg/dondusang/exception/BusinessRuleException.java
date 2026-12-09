package tn.isimg.dondusang.exception;

/** Violation d'une règle métier (âge, délai entre deux dons...) → 400 Bad Request. */
public class BusinessRuleException extends RuntimeException {

    private final String code;

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
