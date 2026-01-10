package run.buildspace.crypto.price.gateway.application.ports.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;

public interface CryptoCurrenciesRepository {
    Page<CryptoCurrency> listCurrencies(String searchTerm, Pageable pageable);
    Page<CryptoCurrency> listCurrencies(Pageable pageable);
}
