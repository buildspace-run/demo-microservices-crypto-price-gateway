package run.buildspace.crypto.price.gateway.application.ports.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import run.buildspace.crypto.price.gateway.application.ports.out.PricesRepository;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@Execution(ExecutionMode.CONCURRENT)
class PricesServiceTest {

    @InjectMocks
    private PricesService pricesService;

    @Mock
    private PricesRepository pricesRepository;

    @Test
    void listCandlesTest() {

        given(pricesRepository.listCandles(Mocks.SYMBOL, Mocks.FROM_DATE, Mocks.TO_DATE, Mocks.INTERVAL)).willReturn(Mocks.CANDLES);
        List<CandleTime> response = pricesService.listCandles(Mocks.SYMBOL, Mocks.FROM_DATE, Mocks.TO_DATE, Mocks.INTERVAL);
        assertEquals(Mocks.CANDLES, response);
    }

    @Test
    void streamCandlesTest() {
        given(pricesRepository.streamCandles(Mocks.SYMBOL, Mocks.INTERVAL)).willReturn(Mocks.STREAM_CANDLES);
        Flux<List<CandleTime>> response = pricesService.streamCandles(Mocks.SYMBOL, Mocks.INTERVAL);
        assertEquals(Mocks.STREAM_CANDLES, response);
    }

    private static class Mocks {
        private Mocks() {
        }
        private static final String SYMBOL = "BTC";
        private static final LocalDateTime FROM_DATE = LocalDateTime.of(2026, 1, 9, 12, 0, 0);
        private static final LocalDateTime TO_DATE = LocalDateTime.of(2026, 1, 9, 12, 1, 0);
        private static final int INTERVAL = 5;

        private static final List<CandleTime> CANDLES = new ArrayList<>();
        private static final Flux<List<CandleTime>> STREAM_CANDLES = Flux.just(new ArrayList<>());
    }
}