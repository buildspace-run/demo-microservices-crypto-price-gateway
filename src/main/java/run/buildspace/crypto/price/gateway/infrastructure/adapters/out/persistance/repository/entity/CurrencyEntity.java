package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "currencies")
public class CurrencyEntity {
    @Id
    private String symbol;
    private String name;

}
