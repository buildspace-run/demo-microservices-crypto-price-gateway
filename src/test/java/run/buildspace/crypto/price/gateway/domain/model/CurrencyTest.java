package run.buildspace.crypto.price.gateway.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import run.buildspace.crypto.price.gateway.domain.exceptions.MandatoryParameterException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Execution(ExecutionMode.CONCURRENT)
class CurrencyTest {

    @Test
    void validArgumentsTest() {
        assertNotNull(Currency.builder().symbol("BTC").name("Bitcoin").build());
    }

    @Test
    void mandatoryParameterMissingTest(){
        Currency.CurrencyBuilder builder = Currency.builder().name("Bitcoin");
        MandatoryParameterException  mpe = assertThrows(MandatoryParameterException.class, builder::build);
        assertEquals("symbol must be informed", mpe.getMessage());
    }
}