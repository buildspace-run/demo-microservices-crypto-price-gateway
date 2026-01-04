package run.buildspace.crypto.price.gateway.application.ports.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import run.buildspace.crypto.price.gateway.domain.model.Currency;


public interface ForListCurrencies {
    Page<Currency> listCurrencies(String searchTerm, Pageable pageable);

}
