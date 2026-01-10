package run.buildspace.crypto.price.gateway.application.ports.out;

import reactor.core.publisher.Flux;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;

import java.time.LocalDateTime;
import java.util.List;

public interface PricesRepository {
    List<CandleTime> listCandles(String id, LocalDateTime fromDate, LocalDateTime toDate, int interval);
    Flux<List<CandleTime>> streamCandles(String id, int interval);
}
