package run.buildspace.crypto.price.gateway.application.ports.services;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListCurrencies;
import run.buildspace.crypto.price.gateway.application.ports.out.CurrenciesRepository;
import run.buildspace.crypto.price.gateway.domain.model.Currency;


@Service
public class CurrenciesService implements ForListCurrencies {

    private final CurrenciesRepository currenciesRepository;

    @Autowired
    public CurrenciesService(CurrenciesRepository currenciesRepository) {
        this.currenciesRepository = currenciesRepository;
    }

    @Override
    public Page<Currency> listCurrencies(String searchTerm, Pageable pageable) {
        if (StringUtils.isBlank(searchTerm)) {
            return currenciesRepository.listCurrencies(pageable);
        }
        return currenciesRepository.listCurrencies(searchTerm, pageable);
    }
}
