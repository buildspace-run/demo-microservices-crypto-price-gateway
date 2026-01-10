package run.buildspace.crypto.price.gateway.application.ports.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListPrices;
import run.buildspace.crypto.price.gateway.application.ports.out.PricesRepository;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PricesService implements ForListPrices {

    private final PricesRepository pricesRepository;
    @Autowired
    public PricesService(PricesRepository pricesRepository) {
        this.pricesRepository = pricesRepository;
    }

    @Override
    public List<CandleTime> listCandles(String id, LocalDateTime fromDate, LocalDateTime toDate, int interval) {
        return pricesRepository.listCandles(id, fromDate, toDate, interval);
    }

    @Override
    public Flux<List<CandleTime>> streamCandles(String id, int interval) {
        return pricesRepository.streamCandles(id, interval);
    }
}
