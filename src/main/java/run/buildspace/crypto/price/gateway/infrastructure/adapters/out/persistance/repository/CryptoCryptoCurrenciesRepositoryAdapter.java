package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import run.buildspace.crypto.price.gateway.application.ports.out.CryptoCurrenciesRepository;
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.entity.CryptoCurrencyEntity;

@Component
public class CryptoCryptoCurrenciesRepositoryAdapter implements CryptoCurrenciesRepository {

    private final JpaCryptoCurrenciesRepository jpaCryptoCurrenciesRepository;

    @Autowired
    public CryptoCryptoCurrenciesRepositoryAdapter(JpaCryptoCurrenciesRepository jpaCryptoCurrenciesRepository) {
        this.jpaCryptoCurrenciesRepository = jpaCryptoCurrenciesRepository;
    }

    @Override
    public Page<CryptoCurrency> listCurrencies(String searchTerm, Pageable pageable) {

        return mapCurrencies(jpaCryptoCurrenciesRepository.findBySearchTerm(searchTerm, pageable));
    }

    @Override
    public Page<CryptoCurrency> listCurrencies(Pageable pageable) {
        return mapCurrencies(jpaCryptoCurrenciesRepository.findAll(pageable));
    }

    private Page<CryptoCurrency> mapCurrencies(Page<CryptoCurrencyEntity> currencyEntity) {
        return currencyEntity.map(entity -> CryptoCurrency.builder().id(entity.getId()).name(entity.getName()).build());
    }
}
