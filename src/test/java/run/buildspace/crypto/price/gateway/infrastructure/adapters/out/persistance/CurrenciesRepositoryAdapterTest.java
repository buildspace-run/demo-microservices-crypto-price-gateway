package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import run.buildspace.crypto.price.gateway.domain.model.Currency;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.JpaCurrenciesRepository;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.entity.CurrencyEntity;
import uk.co.jemos.podam.api.PodamFactoryImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@Execution(ExecutionMode.CONCURRENT)
class CurrenciesRepositoryAdapterTest {

    @InjectMocks
    private CurrenciesRepositoryAdapter currenciesRepositoryAdapter;

    @Mock
    private JpaCurrenciesRepository jpaCurrenciesRepository;

    @Mock
    private Pageable pageable;

    @Test
    void listCurrenciesWithFilterTest() {
        //given
        CurrencyEntity currency = Mocks.currency();
        given(jpaCurrenciesRepository.findBySearchTerm(Mocks.NAME, pageable)).willReturn(Mocks.page(currency));

        //when
        Page<Currency> currencies = currenciesRepositoryAdapter.listCurrencies(Mocks.NAME, pageable);

        //then
        assertEquals(1, currencies.getTotalPages());
        assertEquals(currency.getName(), currencies.getContent().get(0).name());
        assertEquals(currency.getSymbol(), currencies.getContent().get(0).symbol());

    }

    @Test
    void listCurrenciesTest() {
        //given
        CurrencyEntity currency = Mocks.currency();
        given(jpaCurrenciesRepository.findAll(pageable)).willReturn(Mocks.page(currency));

        //when
        Page<Currency> currencies = currenciesRepositoryAdapter.listCurrencies(pageable);

        //then
        assertEquals(1, currencies.getTotalPages());
        assertEquals(currency.getName(), currencies.getContent().get(0).name());
        assertEquals(currency.getSymbol(), currencies.getContent().get(0).symbol());

    }

    private static class Mocks {
        private Mocks() {
        }

        private static final String NAME = "name";

        private static CurrencyEntity currency(){
            return new PodamFactoryImpl().manufacturePojo(CurrencyEntity.class);
        }

        private static Page<CurrencyEntity> page(CurrencyEntity currency) {
            return new PageImpl<>(List.of(currency));
        }
    }
}