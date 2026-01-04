package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import run.buildspace.crypto.price.gateway.application.ports.out.CurrenciesRepository;
import run.buildspace.crypto.price.gateway.domain.model.Currency;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.JpaCurrenciesRepository;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.entity.CurrencyEntity;

@Component
public class CurrenciesRepositoryAdapter implements CurrenciesRepository {

    private final JpaCurrenciesRepository jpaCurrenciesRepository;

    @Autowired
    public CurrenciesRepositoryAdapter(JpaCurrenciesRepository jpaCurrenciesRepository) {
        this.jpaCurrenciesRepository = jpaCurrenciesRepository;
    }

    @Override
    public Page<Currency> listCurrencies(String searchTerm, Pageable pageable) {

        return mapCurrencies(jpaCurrenciesRepository.findBySearchTerm(searchTerm, pageable));
    }

    @Override
    public Page<Currency> listCurrencies(Pageable pageable) {
        return mapCurrencies(jpaCurrenciesRepository.findAll(pageable));
    }

    private Page<Currency> mapCurrencies(Page<CurrencyEntity> currencyEntity) {
        return currencyEntity.map(entity -> Currency.builder().symbol(entity.getSymbol()).name(entity.getName()).build());
    }
}
