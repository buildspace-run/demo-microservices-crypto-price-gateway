package run.buildspace.crypto.price.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.web.reactive.function.client.WebClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@Sql("/test-data/prices.sql")
@Sql(value = "/test-data/clean-prices.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class AppPricesITTest {


    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine").withDatabaseName("test").withUsername("test").withPassword("test");

    private final TestRestTemplate restTemplate;

    private final JdbcTemplate jdbcTemplate;

    @LocalServerPort
    private int serverPort;

    @Autowired
    AppPricesITTest(JdbcTemplate jdbcTemplate, TestRestTemplate restTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.restTemplate = restTemplate;
    }


    @DynamicPropertySource
    static void configureDynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }


    @Test
    void loadApplicationContextTest() {
        assertNotNull(jdbcTemplate);
        assertEquals(1, jdbcTemplate.queryForObject("SELECT 1", Integer.class));
    }



    @ParameterizedTest
    @MethodSource("listCandlesArguments")
    void listPricesTest(String url, List<CandleTime> expectedCandles) throws JsonProcessingException {
        // when
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        String candlesJson = mapper.writeValueAsString(JsonPath.parse(response.getBody()).read("$._embedded.candleTimeList"));
        List<CandleTime> candles = mapper.readValue(candlesJson, new TypeReference<>() {
        });


        assertEquals(expectedCandles.size(), candles.size());
        for (int i = 0; i < expectedCandles.size(); i++) {
            assertEquals(expectedCandles.get(i), candles.get(i));
        }
    }

    @Test
    void sseStreamEmitsCandles() throws Exception {
        // given
        String url = "http://localhost:" + serverPort + "/crypto-currencies/BTCUSDT/candles/stream?interval=FIVE_SECONDS";
        WebClient webClient = WebClient.create();
        List<String> receivedEvents = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        // when
        reactor.core.Disposable subscription = webClient.get()
                .uri(url)
                .accept(org.springframework.http.MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class)
                .take(1)
                .subscribe(
                        event -> {
                            receivedEvents.add(event);
                            latch.countDown();
                        },
                        error -> {
                        }
                );
        boolean completed = latch.await(4, java.util.concurrent.TimeUnit.SECONDS);
        subscription.dispose();

        // then
        assertTrue(completed);
        assertEquals(1, receivedEvents.size());

        String eventJson = receivedEvents.get(0);
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        List<CandleTime> candles = mapper.readValue(eventJson, mapper.getTypeFactory().constructCollectionType(List.class, CandleTime.class));

        assertFalse(candles.isEmpty());

        CandleTime candle = candles.get(0);
        assertNotNull(candle.time());
        assertNotNull(candle.openPrice());
        assertNotNull(candle.highPrice());
        assertNotNull(candle.lowPrice());
        assertNotNull(candle.closePrice());
        assertNotNull(candle.volume());

    }
    private static Stream<Arguments> listCandlesArguments() {
        return Stream.of(
                fiveSecondsArguments(),
                fifteenSecondsArguments(),
                thirtySecondsArguments(),
                oneMinuteArguments(),
                fiveMinutesArguments(),
                fifteenMinutesArguments(),
                thirtyMinutesArguments(),
                oneHourArguments()
        );
    }

    private static Arguments fiveSecondsArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:00:29&interval=FIVE_SECONDS", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 5))
                        .openPrice(new BigDecimal("42008.9"))
                        .highPrice(new BigDecimal("42030.8"))
                        .lowPrice(new BigDecimal("42008.9"))
                        .closePrice(new BigDecimal("42030.8"))
                        .volume(5L)
                        .build(),
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42015.3"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42015.3"))
                        .volume(5L)
                        .build()
        ));
    }

    private static Arguments fifteenSecondsArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:00:29&interval=FIFTEEN_SECONDS", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42030.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42030.8"))
                        .volume(10L)
                        .build()

        ));
    }

    private static Arguments thirtySecondsArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:00:59&interval=THIRTY_SECONDS", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42030.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42030.8"))
                        .volume(10L)
                        .build()
        ));
    }

    private static Arguments oneMinuteArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:01:59&interval=ONE_MINUTE", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 1, 0))
                        .openPrice(new BigDecimal("42031.8"))
                        .highPrice(new BigDecimal("42031.8"))
                        .lowPrice(new BigDecimal("42031.8"))
                        .closePrice(new BigDecimal("42031.8"))
                        .volume(1L)
                        .build(),
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42030.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42030.8"))
                        .volume(10L)
                        .build()
        ));
    }

    private static Arguments fiveMinutesArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:09:59&interval=FIVE_MINUTES", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 5, 0))
                        .openPrice(new BigDecimal("42031.8"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("42031.8"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(3L)
                        .build(),
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(13L)
                        .build()
        ));
    }

    private static Arguments fifteenMinutesArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:29:59&interval=FIFTEEN_MINUTES", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 15, 0))
                        .openPrice(new BigDecimal("42031.8"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("42031.8"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(3L)
                        .build(),
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(16L)
                        .build()
        ));
    }

    private static Arguments thirtyMinutesArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T12:59:59&interval=THIRTY_MINUTES", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 30, 0))
                        .openPrice(new BigDecimal("42031.8"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("42031.8"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(3L)
                        .build(),
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(19L)
                        .build()
        ));
    }

    private static Arguments oneHourArguments() {
        return Arguments.of("/crypto-currencies/BTCUSDT/candles?fromDate=2024-01-01T12:00:00&toDate=2024-01-01T13:59:59&interval=ONE_HOUR", List.of(
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 13, 0, 0))
                        .openPrice(new BigDecimal("42031.8"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("42031.8"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(3L)
                        .build(),
                CandleTime.builder()
                        .time(LocalDateTime.of(2024, 1, 1, 12, 0, 0))
                        .openPrice(new BigDecimal("42000.5"))
                        .highPrice(new BigDecimal("42033.8"))
                        .lowPrice(new BigDecimal("41998.2"))
                        .closePrice(new BigDecimal("42033.8"))
                        .volume(22L)
                        .build()
        ));
    }
}