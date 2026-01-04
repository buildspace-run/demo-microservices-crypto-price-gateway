package run.buildspace.crypto.price.gateway.infrastructure.adapters.in;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListCurrencies;
import run.buildspace.crypto.price.gateway.domain.model.Currency;
import uk.co.jemos.podam.api.PodamFactoryImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
@Execution(ExecutionMode.CONCURRENT)
class CurrenciesControllerTest {

    @InjectMocks
    private CurrenciesController currenciesController;

    @Mock
    private ForListCurrencies forListCurrencies;

    @Mock
    private Pageable pageable;

    @Test
    void listCurrencies() {
        //given
        Currency currency = Mocks.currency();
        PagedResourcesAssembler<Currency> pagedResourcesAssembler = new Mocks.MockedAssembler<>(currency);
        given(forListCurrencies.listCurrencies(Mocks.NAME, pageable)).willReturn(Mocks.page(currency));


        //when
        PagedModel<EntityModel<Currency>> response =  currenciesController.listCurrencies(Mocks.NAME, pageable, pagedResourcesAssembler);

        //then
        response.getContent().stream().forEach(it -> assertEquals(it.getContent(), currency));

    }

    private static class Mocks {
        private Mocks() {
        }

        private static final String NAME = "name";

        private static Currency currency(){
            return new PodamFactoryImpl().manufacturePojo(Currency.class);
        }

        private static Page<Currency> page(Currency currency) {
            return new PageImpl<>(List.of(currency));
        }

        private static class MockedAssembler<T> extends PagedResourcesAssembler<T> {

            private final T currency;

            public MockedAssembler(T currency){
                super(mock(), mock());
                this.currency = currency;
            }

            @Override
            public @NotNull PagedModel<EntityModel<T>> toModel(@NotNull Page<T> entity) {
                return PagedModel.of(List.of(EntityModel.of(currency)), new PagedModel.PageMetadata(1, 1, 1, 1));

            }
        }
    }


}