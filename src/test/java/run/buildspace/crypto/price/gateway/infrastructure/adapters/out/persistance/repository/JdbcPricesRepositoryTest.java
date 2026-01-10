package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository;

import lombok.Builder;
import org.h2.tools.SimpleResultSet;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.Mockito;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import reactor.core.publisher.Flux;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.JdbcPricesRepository.GET_LAST_CANDLE;
import static run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.JdbcPricesRepository.LIST_CANDLES;
import static run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.Utils.linkedMapOf;


@Execution(ExecutionMode.CONCURRENT)
class JdbcPricesRepositoryTest {



    private JdbcPricesRepository repository;

    @Test
    void listCandlesTest() {
        //given
        List<Map<String, Object>> mockedResponse = List.of(
                candleToMap(Mocks.FIRST_CANDLE),
                candleToMap(Mocks.SECOND_CANDLE)
        );

        Map<String, Object> expectedParams = Map.of(
                JdbcPricesRepository.Input.ID, Mocks.SYMBOL,
                JdbcPricesRepository.Input.INTERVAL, Mocks.INTERVAL,
                JdbcPricesRepository.Input.FROM_DATE, Mocks.FROM_DATE,
                JdbcPricesRepository.Input.TO_DATE, Mocks.TO_DATE
        );

        NamedParameterJdbcTemplate namedParameterJdbcTemplate = Mocks.MockedNamedParameterJdbcTemplate.builder()
                .mockedResponse(mockedResponse)
                .expectedSql(LIST_CANDLES)
                .expectedParams(expectedParams).build();

        repository = new JdbcPricesRepository(namedParameterJdbcTemplate);


        //when
        List<CandleTime> response = repository.listCandles(Mocks.SYMBOL, Mocks.FROM_DATE, Mocks.TO_DATE, Mocks.INTERVAL);

        //then
        assertEquals(2, response.size());
        assertEquals(Mocks.FIRST_CANDLE, response.get(0));
        assertEquals(Mocks.SECOND_CANDLE, response.get(1));
    }

    @Test
    void listCandlesNoDataTest() {
        //given
        List<Map<String, Object>> mockedResponse = new ArrayList<>();

        Map<String, Object> expectedParams = Map.of(
                JdbcPricesRepository.Input.ID, Mocks.SYMBOL,
                JdbcPricesRepository.Input.INTERVAL, Mocks.INTERVAL,
                JdbcPricesRepository.Input.FROM_DATE, Mocks.FROM_DATE,
                JdbcPricesRepository.Input.TO_DATE, Mocks.TO_DATE
        );

        NamedParameterJdbcTemplate namedParameterJdbcTemplate = Mocks.MockedNamedParameterJdbcTemplate.builder()
                .mockedResponse(mockedResponse)
                .expectedSql(LIST_CANDLES)
                .expectedParams(expectedParams).build();

        repository = new JdbcPricesRepository(namedParameterJdbcTemplate);


        //when
        List<CandleTime> response = repository.listCandles(Mocks.SYMBOL, Mocks.FROM_DATE, Mocks.TO_DATE, Mocks.INTERVAL);

        //then
        assertEquals(0, response.size());
    }

    @Test
    void streamCandlesTest() throws InterruptedException {
        //given
        List<Map<String, Object>> mockedResponse = List.of(
                candleToMap(Mocks.FIRST_CANDLE),
                candleToMap(Mocks.SECOND_CANDLE)
        );

        Map<String, Object> expectedParams = Map.of(
                JdbcPricesRepository.Input.ID, Mocks.SYMBOL,
                JdbcPricesRepository.Input.INTERVAL, Mocks.INTERVAL
        );
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = Mocks.MockedNamedParameterJdbcTemplate.builder()
                .mockedResponse(mockedResponse)
                .expectedSql(GET_LAST_CANDLE)
                .expectedParams(expectedParams).build();

        repository = new JdbcPricesRepository(namedParameterJdbcTemplate);


        //when
        Flux<List<CandleTime>> response = repository.streamCandles(Mocks.SYMBOL, Mocks.INTERVAL);

        //then
        CountDownLatch latch = new CountDownLatch(1);
        response.subscribe(candles -> {
            assertEquals(2, candles.size());
            assertEquals(Mocks.FIRST_CANDLE, candles.get(0));
            assertEquals(Mocks.SECOND_CANDLE, candles.get(1));
            latch.countDown();
        });
        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }
    @Test
    void streamCandlesNoDataTest() throws InterruptedException {
        //given
        List<Map<String, Object>> mockedResponse =  new ArrayList<>();

        Map<String, Object> expectedParams = Map.of(
                JdbcPricesRepository.Input.ID, Mocks.SYMBOL,
                JdbcPricesRepository.Input.INTERVAL, Mocks.INTERVAL
        );
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = Mocks.MockedNamedParameterJdbcTemplate.builder()
                .mockedResponse(mockedResponse)
                .expectedSql(GET_LAST_CANDLE)
                .expectedParams(expectedParams).build();

        repository = new JdbcPricesRepository(namedParameterJdbcTemplate);


        //when
        Flux<List<CandleTime>> response = repository.streamCandles(Mocks.SYMBOL, Mocks.INTERVAL);

        //then
        CountDownLatch latch = new CountDownLatch(1);
        response.subscribe(it -> latch.countDown());
        assertFalse(latch.await(2, TimeUnit.SECONDS));
    }

    private Map<String, Object> candleToMap(CandleTime candle) {

        return linkedMapOf(JdbcPricesRepository.Response.TIME, Timestamp.valueOf(candle.time()),
                JdbcPricesRepository.Response.OPEN_PRICE, candle.openPrice(),
                JdbcPricesRepository.Response.HIGH_PRICE, candle.highPrice(),
                JdbcPricesRepository.Response.LOW_PRICE, candle.lowPrice(),
                JdbcPricesRepository.Response.CLOSE_PRICE, candle.closePrice(),
                JdbcPricesRepository.Response.VOLUME, candle.volume());
    }

    private static class Mocks {
        private Mocks() {
        }

        private static final String SYMBOL = "BTC";
        private static final LocalDateTime FROM_DATE = LocalDateTime.of(2026, 1, 9, 12, 0, 0);
        private static final LocalDateTime TO_DATE = LocalDateTime.of(2026, 1, 9, 12, 1, 0);
        private static final int INTERVAL = 5;

        private static final CandleTime FIRST_CANDLE = CandleTime.builder()
                .time(FROM_DATE)
                .openPrice(BigDecimal.valueOf(100))
                .highPrice(BigDecimal.valueOf(200))
                .lowPrice(BigDecimal.valueOf(50))
                .closePrice(BigDecimal.valueOf(150))
                .volume(50L)
                .build();

        private static final CandleTime SECOND_CANDLE = CandleTime.builder()
                .time(TO_DATE)
                .openPrice(BigDecimal.valueOf(200))
                .highPrice(BigDecimal.valueOf(400))
                .lowPrice(BigDecimal.valueOf(30))
                .closePrice(BigDecimal.valueOf(350))
                .volume(51L)
                .build();

        private static class MockedNamedParameterJdbcTemplate extends NamedParameterJdbcTemplate {
            static final Function<Object, Integer> TYPE_OF = value -> switch (value) {
                case String s -> Types.VARCHAR;
                case BigDecimal bd -> Types.DECIMAL;
                case Long l -> Types.BIGINT;
                case Timestamp ts -> Types.TIMESTAMP;
                default -> Types.OTHER;
            };
            private final String expectedSql;
            private final Map<String, ?> expectedParams;
            private final List<Map<String, Object>> mockedResponse;

            @Builder
            public MockedNamedParameterJdbcTemplate(String expectedSql, Map<String, ?> expectedParams, List<Map<String, Object>> mockedResponse) {
                super(Mockito.mock(DataSource.class));
                this.expectedSql = expectedSql;
                this.expectedParams = expectedParams;
                this.mockedResponse = mockedResponse;
            }


            @Override
            public <T> T query(@NotNull String sql, @NotNull Map<String, ?> paramMap, @NotNull ResultSetExtractor<T> rse) throws DataAccessException {
                SimpleResultSet rs = new SimpleResultSet();
                if (!mockedResponse.isEmpty()) {
                    mockedResponse.getFirst().forEach((key, value) -> rs.addColumn(key, TYPE_OF.apply(value), 50, 50));
                }
                for (Map<String, ?> row : mockedResponse) {
                    rs.addRow(row.values().toArray());
                }
                assertEquals(expectedSql, sql);
                assertEquals(expectedParams, paramMap);
                try {
                    return rse.extractData(rs);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}