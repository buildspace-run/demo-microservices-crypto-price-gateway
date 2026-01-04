package run.buildspace.crypto.price.gateway.domain.exceptions;

public class MandatoryParameterException extends RuntimeException {
    public MandatoryParameterException(String message) {
        super(message);
    }
}
