package run.buildspace.crypto.price.gateway.application.ports.in;

import reactor.core.publisher.Flux;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;

import java.time.LocalDateTime;
import java.util.List;

public interface ForListPrices {
    List<CandleTime> listCandles(String id, LocalDateTime fromDate, LocalDateTime toDate, int seconds);
    Flux<List<CandleTime>> streamCandles(String id, int seconds);
}
