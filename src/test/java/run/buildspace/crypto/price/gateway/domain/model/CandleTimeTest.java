package run.buildspace.crypto.price.gateway.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import run.buildspace.crypto.price.gateway.domain.exceptions.MandatoryParameterException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Execution(ExecutionMode.CONCURRENT)
class CandleTimeTest {

    @Test
    void validArgumentsTest() {
        assertNotNull(CandleTime.builder().time(LocalDateTime.now()).openPrice(new BigDecimal("1")).highPrice(new BigDecimal("2")).lowPrice(new BigDecimal("3")).closePrice(new BigDecimal("4")).volume(5L).build());
    }

    @Test
    void mandatoryParameterMissingTest(){
        CandleTime.CandleTimeBuilder builder = CandleTime.builder().openPrice(new BigDecimal("1"));
        MandatoryParameterException mpe = assertThrows(MandatoryParameterException.class, builder::build);
        assertEquals("time must be informed", mpe.getMessage());
    }
}