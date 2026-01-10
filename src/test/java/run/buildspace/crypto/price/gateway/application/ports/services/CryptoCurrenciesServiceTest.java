package run.buildspace.crypto.price.gateway.application.ports.services;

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
import run.buildspace.crypto.price.gateway.application.ports.out.CryptoCurrenciesRepository;
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;
import uk.co.jemos.podam.api.PodamFactoryImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@Execution(ExecutionMode.CONCURRENT)
class CryptoCurrenciesServiceTest {

    @Mock
    private CryptoCurrenciesRepository cryptoCurrenciesRepository;

    @Mock
    private Pageable pageable;

    @InjectMocks
    private CryptoCurrenciesService currenciesService;


    @Test
    void listCryptoCurrenciesTest() {
        //given
        CryptoCurrency cryptoCurency = Mocks.currency();
        given(cryptoCurrenciesRepository.listCurrencies(pageable)).willReturn(Mocks.page(cryptoCurency));

        //when
        Page<CryptoCurrency> currencies = currenciesService.listCryptoCurrencies(null, pageable);

        //then
        assertEquals(1, currencies.getTotalPages());
        assertEquals(cryptoCurency.name(), currencies.getContent().get(0).name());
        assertEquals(cryptoCurency.id(), currencies.getContent().get(0).id());
    }

    @Test
    void listCryptoCurrenciesWithFilterTest() {
        //given
        CryptoCurrency cryptoCurency = Mocks.currency();
        given(cryptoCurrenciesRepository.listCurrencies(Mocks.NAME, pageable)).willReturn(Mocks.page(cryptoCurency));

        //when
        Page<CryptoCurrency> currencies = currenciesService.listCryptoCurrencies(Mocks.NAME, pageable);

        //then
        assertEquals(1, currencies.getTotalPages());
        assertEquals(cryptoCurency.name(), currencies.getContent().get(0).name());
        assertEquals(cryptoCurency.id(), currencies.getContent().get(0).id());
    }

    private static class Mocks {
        private Mocks() {
        }

        private static final String NAME = "name";

        private static CryptoCurrency currency(){
            return new PodamFactoryImpl().manufacturePojo(CryptoCurrency.class);
        }

        private static Page<CryptoCurrency> page(CryptoCurrency cryptoCurency) {
            return new PageImpl<>(List.of(cryptoCurency));
        }
    }

}
