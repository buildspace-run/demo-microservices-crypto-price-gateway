package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository;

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
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.entity.CryptoCurrencyEntity;
import uk.co.jemos.podam.api.PodamFactoryImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@Execution(ExecutionMode.CONCURRENT)
class CryptoCurrenciesRepositoryAdapterTest {

    @InjectMocks
    private CryptoCryptoCurrenciesRepositoryAdapter cryptoCurrenciesRepositoryAdapter;

    @Mock
    private JpaCryptoCurrenciesRepository jpaCryptoCurrenciesRepository;

    @Mock
    private Pageable pageable;

    @Test
    void listCryptoCurrenciesWithFilterTest() {
        //given
        CryptoCurrencyEntity currency = Mocks.cryptoCurrency();
        given(jpaCryptoCurrenciesRepository.findBySearchTerm(Mocks.NAME, pageable)).willReturn(Mocks.page(currency));

        //when
        Page<CryptoCurrency> currencies = cryptoCurrenciesRepositoryAdapter.listCurrencies(Mocks.NAME, pageable);

        //then
        assertEquals(1, currencies.getTotalPages());
        assertEquals(currency.getName(), currencies.getContent().getFirst().name());
        assertEquals(currency.getId(), currencies.getContent().getFirst().id());

    }

    @Test
    void listCryptoCurrenciesTest() {
        //given
        CryptoCurrencyEntity currency = Mocks.cryptoCurrency();
        given(jpaCryptoCurrenciesRepository.findAll(pageable)).willReturn(Mocks.page(currency));

        //when
        Page<CryptoCurrency> currencies = cryptoCurrenciesRepositoryAdapter.listCurrencies(pageable);

        //then
        assertEquals(1, currencies.getTotalPages());
        assertEquals(currency.getName(), currencies.getContent().getFirst().name());
        assertEquals(currency.getId(), currencies.getContent().getFirst().id());

    }

    private static class Mocks {
        private Mocks() {
        }

        private static final String NAME = "name";

        private static CryptoCurrencyEntity cryptoCurrency(){
            return new PodamFactoryImpl().manufacturePojo(CryptoCurrencyEntity.class);
        }

        private static Page<CryptoCurrencyEntity> page(CryptoCurrencyEntity currency) {
            return new PageImpl<>(List.of(currency));
        }
    }
}