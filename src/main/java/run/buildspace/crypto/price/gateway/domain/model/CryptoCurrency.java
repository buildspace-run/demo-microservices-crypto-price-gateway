package run.buildspace.crypto.price.gateway.domain.model;

import lombok.Builder;
import run.buildspace.crypto.price.gateway.domain.exceptions.MandatoryParameterException;

import java.io.Serializable;

@Builder
public record CryptoCurrency(String id, String name) implements Serializable {
    public CryptoCurrency {
        validate("id", id);
        validate("name", name);
    }

    private void validate(String field, Object value) {
        if (value == null) {
            throw new MandatoryParameterException(field + " must be informed");
        }
    }
}
