package run.buildspace.crypto.price.gateway.infrastructure.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListCryptoCurrencies;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListPrices;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.in.dto.PriceInterval;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@RestController
@Tag(name = "Currencies", description = "Endpoints for managing and querying cryptocurrency data")
public class CryptoCurrenciesController {

    private final ForListCryptoCurrencies forListCryptoCurrencies;

    private final ForListPrices forListPrices;

    @Autowired
    public CryptoCurrenciesController(ForListCryptoCurrencies forListCryptoCurrencies, ForListPrices forListPrices) {
        this.forListCryptoCurrencies = forListCryptoCurrencies;
        this.forListPrices = forListPrices;
    }


    @GetMapping("/crypto-currencies")
    @Operation(summary = "List all cryptocurrencies", description = "Returns a paginated list of cryptocurrencies available in the system.")
    public PagedModel<EntityModel<CryptoCurrency>> listCurrencies(
            @Parameter(description = "Search term to filter currencies by name or symbol (e.g. 'BTC', 'Bitcoin')") @RequestParam(value = "searchTerm", required = false) String searchTerm,
            @ParameterObject @PageableDefault(size = 50) Pageable pageable,
            PagedResourcesAssembler<CryptoCurrency> assembler) {
        return assembler.toModel(forListCryptoCurrencies.listCryptoCurrencies(searchTerm, pageable));
    }

    @GetMapping("/crypto-currencies/{crypto-currency-id}/candles")
    @Operation(summary = "Get historical candles", description = "Returns a list of OHLCV (Open, High, Low, Close, Volume) candles for a specific cryptocurrency and time interval.")
    public CollectionModel<CandleTime> listCandles(
            @Parameter(description = "Cryptocurrency ID (e.g., 'BTCUSDT')") @PathVariable(value = "crypto-currency-id") String id,
            @Parameter(description = "Start date for the range (ISO 8601 format, e.g. '2023-01-01T12:00:00')") @RequestParam(value = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @Parameter(description = "End date for the range (ISO 8601 format). Defaults to NOW.") @RequestParam(value = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @Parameter(description = "Time interval for each candle") @RequestParam("interval") PriceInterval interval) {
        fromDate = defaultFromDate(fromDate, toDate);
        toDate = defaultToDate(toDate);
        return CollectionModel.of(forListPrices.listCandles(id, fromDate, toDate, interval.getSeconds()));
    }

    @GetMapping("/crypto-currencies/{crypto-currency-id}/candles/stream")
    @Operation(summary = "Stream candles", description = "Stream real-time OHLCV candles via Server-Sent Events (SSE).")
    public SseEmitter streamPrice(
            @Parameter(description = "Cryptocurrency ID (e.g., 'BTCUSDT')") @PathVariable(value = "crypto-currency-id") String id,
            @Parameter(description = "Time interval for the streamed candles") @RequestParam("interval") PriceInterval interval) {
        SseEmitter emitter = new SseEmitter(30000L);
        forListPrices.streamCandles(id, interval.getSeconds()).subscribe(candles -> {
                    try {
                        emitter.send(SseEmitter.event()
                                .data(candles, org.springframework.http.MediaType.APPLICATION_JSON)
                                .name("candle"));
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                },
                emitter::completeWithError,
                emitter::complete);

        return emitter;

    }

    private LocalDateTime defaultFromDate(LocalDateTime fromDate, LocalDateTime toDate) {
        return Optional.ofNullable(fromDate).orElse(toDate == null ? this.now().minusDays(1) : toDate.minusDays(1));

    }

    private LocalDateTime defaultToDate(LocalDateTime toDate) {
        return Objects.requireNonNullElseGet(toDate, this::now);
    }

    LocalDateTime now() {
        return LocalDateTime.now();
    }

}
