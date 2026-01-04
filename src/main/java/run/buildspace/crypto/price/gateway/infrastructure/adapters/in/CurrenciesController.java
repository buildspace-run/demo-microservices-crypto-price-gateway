package run.buildspace.crypto.price.gateway.infrastructure.adapters.in;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import run.buildspace.crypto.price.gateway.application.ports.in.ForListCurrencies;
import run.buildspace.crypto.price.gateway.domain.model.Currency;

@RestController
public class CurrenciesController {

    private final ForListCurrencies forListCurrencies;

    @Autowired
    public CurrenciesController(ForListCurrencies forListCurrencies) {
        this.forListCurrencies = forListCurrencies;
    }


    @GetMapping("/currencies")
    public PagedModel<EntityModel<Currency>> listCurrencies(@RequestParam(value = "searchTerm",required = false) String searchTerm, @PageableDefault(size = 50) Pageable pageable, PagedResourcesAssembler<Currency> assembler) {
        return assembler.toModel(forListCurrencies.listCurrencies(searchTerm, pageable));
    }
}
