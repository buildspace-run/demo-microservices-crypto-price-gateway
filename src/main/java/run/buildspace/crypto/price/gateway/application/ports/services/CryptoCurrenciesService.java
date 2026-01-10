package run.buildspace.crypto.price.gateway.application.ports.services;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListCryptoCurrencies;
import run.buildspace.crypto.price.gateway.application.ports.out.CryptoCurrenciesRepository;
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;


@Service
public class CryptoCurrenciesService implements ForListCryptoCurrencies {

    private final CryptoCurrenciesRepository cryptoCurrenciesRepository;

    @Autowired
    public CryptoCurrenciesService(CryptoCurrenciesRepository cryptoCurrenciesRepository) {
        this.cryptoCurrenciesRepository = cryptoCurrenciesRepository;
    }

    @Override
    public Page<CryptoCurrency> listCryptoCurrencies(String searchTerm, Pageable pageable) {
        if (StringUtils.isBlank(searchTerm)) {
            return cryptoCurrenciesRepository.listCurrencies(pageable);
        }
        return cryptoCurrenciesRepository.listCurrencies(searchTerm, pageable);
    }
}
