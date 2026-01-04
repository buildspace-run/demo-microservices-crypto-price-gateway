package run.buildspace.crypto.price.gateway.application.ports.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import run.buildspace.crypto.price.gateway.domain.model.Currency;

public interface CurrenciesRepository {
    Page<Currency> listCurrencies(String searchTerm, Pageable pageable);
    Page<Currency> listCurrencies(Pageable pageable);
}
