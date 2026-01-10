package run.buildspace.crypto.price.gateway.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import run.buildspace.crypto.price.gateway.domain.exceptions.MandatoryParameterException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Execution(ExecutionMode.CONCURRENT)
class CryptoCurrencyTest {

    @Test
    void validArgumentsTest() {
        assertNotNull(CryptoCurrency.builder().id("BTC").name("Bitcoin").build());
    }

    @Test
    void mandatoryParameterMissingTest(){
        CryptoCurrency.CryptoCurrencyBuilder builder = CryptoCurrency.builder().name("Bitcoin");
        MandatoryParameterException  mpe = assertThrows(MandatoryParameterException.class, builder::build);
        assertEquals("id must be informed", mpe.getMessage());
    }
}