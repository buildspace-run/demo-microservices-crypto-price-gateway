package run.buildspace.crypto.price.gateway.infrastructure.adapters.in;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import reactor.core.publisher.Flux;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListCryptoCurrencies;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListPrices;
import run.buildspace.crypto.price.gateway.domain.model.CandleTime;
import run.buildspace.crypto.price.gateway.domain.model.CryptoCurrency;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.in.dto.PriceInterval;
import uk.co.jemos.podam.api.PodamFactoryImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(CryptoCurrenciesController.class)
@Import(org.springframework.hateoas.config.HateoasConfiguration.class)
class CryptoCurrenciesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ForListCryptoCurrencies forListCryptoCurrencies;

    @MockitoBean
    private ForListPrices forListPrices;

    @MockitoSpyBean
    private CryptoCurrenciesController cryptoCurrenciesController;

    @Test
    void listCryptoCurrenciesTest() throws Exception {
        // given
        CryptoCurrency cryptoCurency = Mocks.CRYPTO_CURENCY;
        given(forListCryptoCurrencies.listCryptoCurrencies(eq(Mocks.NAME), any())).willReturn(new PageImpl<>(List.of(cryptoCurency), PageRequest.of(0, 50), 1));

        // when
        MvcResult result = mockMvc.perform(get("/crypto-currencies").param("searchTerm", Mocks.NAME)).andExpect(status().isOk()).andReturn();

        // then
        String json = result.getResponse().getContentAsString();
        PagedModel<EntityModel<CryptoCurrency>> response = objectMapper.readValue(json, new TypeReference<>() {
        });

        assertEquals(1, response.getContent().size());
        assertEquals(cryptoCurency.id(), response.getContent().iterator().next().getContent().id());
    }

    @Test
    void listPricesTest() throws Exception {
        // given
        given(forListPrices.listCandles(Mocks.SYMBOL, Mocks.FROM_DATE, Mocks.TO_DATE, Mocks.INTERVAL.getSeconds())).willReturn(Mocks.CANDLES);

        // when
        MvcResult result = mockMvc.perform(get("/crypto-currencies/{id}/candles", Mocks.SYMBOL).param("fromDate", Mocks.FROM_DATE.toString()).param("toDate", Mocks.TO_DATE.toString()).param("interval", Mocks.INTERVAL.name())).andExpect(status().isOk()).andReturn();

        // then
        String json = result.getResponse().getContentAsString();
        CollectionModel<CandleTime> response = objectMapper.readValue(json, new TypeReference<>() {
        });

        assertEquals(Mocks.CANDLES, response.getContent().stream().toList());
    }

    @Test
    void listPricesNoFromDateTest() throws Exception {
        // given
        LocalDateTime expectedFromDate = Mocks.TO_DATE.minusDays(1);
        given(forListPrices.listCandles(Mocks.SYMBOL, expectedFromDate, Mocks.TO_DATE, Mocks.INTERVAL.getSeconds())).willReturn(Mocks.CANDLES);

        // when
        MvcResult result = mockMvc.perform(get("/crypto-currencies/{id}/candles", Mocks.SYMBOL).param("toDate", Mocks.TO_DATE.toString()).param("interval", Mocks.INTERVAL.name())).andExpect(status().isOk()).andReturn();

        // then
        String json = result.getResponse().getContentAsString();
        CollectionModel<CandleTime> response = objectMapper.readValue(json, new TypeReference<>() {
        });

        assertEquals(Mocks.CANDLES, response.getContent().stream().toList());
    }

    @Test
    void listPricesNoDatesInformedTest() throws Exception {
        // given
        given(cryptoCurrenciesController.now()).willReturn(Mocks.NOW);
        given(forListPrices.listCandles(Mocks.SYMBOL, Mocks.NOW.minusDays(1), Mocks.NOW, Mocks.INTERVAL.getSeconds())).willReturn(Mocks.CANDLES);

        // when
        MvcResult result = mockMvc.perform(get("/crypto-currencies/{id}/candles", Mocks.SYMBOL).param("interval", Mocks.INTERVAL.name())).andExpect(status().isOk()).andReturn();

        // then
        String json = result.getResponse().getContentAsString();
        CollectionModel<CandleTime> response = objectMapper.readValue(json, new TypeReference<>() {
        });

        assertEquals(Mocks.CANDLES, response.getContent().stream().toList());
    }

    @Test
    void streamPriceTest() throws Exception {
        // given
        given(forListPrices.streamCandles(Mocks.SYMBOL, Mocks.INTERVAL.getSeconds())).willReturn(Flux.just(Mocks.CANDLES));

        // when
        MvcResult result = mockMvc.perform(get("/crypto-currencies/{id}/candles/stream", Mocks.SYMBOL).param("interval", Mocks.INTERVAL.name()).accept(MediaType.TEXT_EVENT_STREAM)).andExpect(status().isOk()).andExpect(request().asyncStarted()).andReturn();

        mockMvc.perform(asyncDispatch(result)).andExpect(status().isOk());

        // then
        String sseContent = result.getResponse().getContentAsString();
        assertThat(sseContent).contains("data:");

        String jsonData = sseContent.split("data:")[1].trim();
        List<CandleTime> response = objectMapper.readValue(jsonData, new TypeReference<>() {
        });

        assertEquals(Mocks.CANDLES, response);
    }


    private static class Mocks {
        private Mocks() {
        }

        private static final String SYMBOL = "BTC";
        private static final String NAME = "Bitcoin";
        private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 10, 12, 0, 0);
        private static final LocalDateTime FROM_DATE = LocalDateTime.of(2026, 1, 9, 12, 0, 0);
        private static final LocalDateTime TO_DATE = LocalDateTime.of(2026, 1, 9, 12, 1, 0);
        private static final PriceInterval INTERVAL = PriceInterval.ONE_MINUTE;

        private static final CryptoCurrency CRYPTO_CURENCY = new PodamFactoryImpl().manufacturePojo(CryptoCurrency.class);

        private static final CandleTime FIRST_CANDLE = CandleTime.builder().time(FROM_DATE).openPrice(BigDecimal.valueOf(100)).highPrice(BigDecimal.valueOf(200)).lowPrice(BigDecimal.valueOf(50)).closePrice(BigDecimal.valueOf(150)).volume(50L).build();

        private static final CandleTime SECOND_CANDLE = CandleTime.builder().time(TO_DATE).openPrice(BigDecimal.valueOf(200)).highPrice(BigDecimal.valueOf(400)).lowPrice(BigDecimal.valueOf(30)).closePrice(BigDecimal.valueOf(350)).volume(51L).build();

        private static final List<CandleTime> CANDLES = List.of(FIRST_CANDLE, SECOND_CANDLE);
    }
}