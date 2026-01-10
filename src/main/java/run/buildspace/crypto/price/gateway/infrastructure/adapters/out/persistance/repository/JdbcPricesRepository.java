package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import run.buildspace.crypto.price.gateway.application.ports.out.PricesRepository;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;
import org.apache.commons.collections4.CollectionUtils;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcPricesRepository implements PricesRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public JdbcPricesRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    static final String LIST_CANDLES = """
            SELECT DATE_BIN(
                      MAKE_INTERVAL(SECS => :INTERVAL),
                      TS,
                      '2001-01-01 00:00:00') AS CANDLE_TIME,
                (ARRAY_AGG(PRICE ORDER BY TS ASC))[1] AS OPEN_PRICE,
                    MAX(PRICE) AS HIGH_PRICE,
                    MIN(PRICE) AS LOW_PRICE,
                    (ARRAY_AGG(PRICE ORDER BY TS DESC))[1] AS CLOSE_PRICE,
                    COUNT(*) AS TICK_VOLUME
            
            FROM PRICE_HISTORY
             WHERE ID = :ID AND TS BETWEEN :FROM_DATE AND :TO_DATE
            GROUP BY 1
            ORDER BY 1 DESC
            FETCH FIRST 60 ROW ONLY;
            """;

    static final String GET_LAST_CANDLE = """
            SELECT
                DATE_BIN(MAKE_INTERVAL(SECS => :INTERVAL), TS, TIMESTAMPTZ '2001-01-01 00:00:00') AS CANDLE_TIME,
                (ARRAY_AGG(PRICE ORDER BY TS ASC))[1] AS OPEN_PRICE,
                MAX(PRICE) AS HIGH_PRICE,
                MIN(PRICE) AS LOW_PRICE,
                (ARRAY_AGG(PRICE ORDER BY TS DESC))[1] AS CLOSE_PRICE,
            
                COUNT(*) AS TICK_VOLUME
            FROM
                PRICE_HISTORY
            WHERE
                ID = :ID
                AND TS >= CURRENT_TIMESTAMP - MAKE_INTERVAL(SECS => :INTERVAL * 3)
            GROUP BY
                1
            ORDER BY
                1 DESC
            FETCH FIRST
                2 ROWS ONLY
            """;

    @Override
    public List<CandleTime> listCandles(String id, LocalDateTime fromDate, LocalDateTime toDate, int interval) {
        List<CandleTime> response = namedParameterJdbcTemplate.query(LIST_CANDLES, Map.of(
                Input.ID, id,
                Input.INTERVAL, interval,
                Input.FROM_DATE, fromDate,
                Input.TO_DATE, toDate
        ), this::mapCandle);

        return Optional.ofNullable(response).orElse(new ArrayList<>());
    }

    @Override
    public Flux<List<CandleTime>> streamCandles(String id, int interval) {
        return Flux.interval(Duration.ofSeconds(1))
                .flatMap(sequence -> Mono.fromCallable(() -> {
                    Map<String, Object> params = Map.of(
                            Input.ID, id,
                            Input.INTERVAL, interval
                    );

                    List<CandleTime> response = namedParameterJdbcTemplate.query(GET_LAST_CANDLE, params, this::mapCandle);
                    return Optional.ofNullable(response).orElse(new ArrayList<>());
                }).subscribeOn(Schedulers.boundedElastic()))
                .filter(CollectionUtils::isNotEmpty);

    }

    private List<CandleTime> mapCandle(ResultSet rs) throws SQLException {
        List<CandleTime> response = new ArrayList<>();
        while (rs.next()) {
            response.add(CandleTime.builder()
                    .time(rs.getTimestamp(Response.TIME).toLocalDateTime())
                    .openPrice(rs.getBigDecimal(Response.OPEN_PRICE))
                    .highPrice(rs.getBigDecimal(Response.HIGH_PRICE))
                    .lowPrice(rs.getBigDecimal(Response.LOW_PRICE))
                    .closePrice(rs.getBigDecimal(Response.CLOSE_PRICE))
                    .volume(rs.getLong(Response.VOLUME))
                    .build());
        }
        return response;
    }


     static class Input {

        private Input() {}
       static final String ID = "ID";
       static final String INTERVAL = "INTERVAL";
       static final String FROM_DATE = "FROM_DATE";
       static final String TO_DATE = "TO_DATE";


    }

    static class Response {
        private Response() {
        }

       static final String TIME = "CANDLE_TIME";
       static final String OPEN_PRICE = "OPEN_PRICE";
       static final String HIGH_PRICE = "HIGH_PRICE";
       static final String LOW_PRICE = "LOW_PRICE";
       static final String CLOSE_PRICE = "CLOSE_PRICE";
       static final String VOLUME = "TICK_VOLUME";

    }
}
