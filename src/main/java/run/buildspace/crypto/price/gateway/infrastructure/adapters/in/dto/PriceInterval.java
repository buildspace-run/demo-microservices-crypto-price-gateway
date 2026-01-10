package run.buildspace.crypto.price.gateway.infrastructure.adapters.in.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PriceInterval {
    FIVE_SECONDS(5), FIFTEEN_SECONDS(15), THIRTY_SECONDS(30), ONE_MINUTE(60), FIVE_MINUTES(300), FIFTEEN_MINUTES(900), THIRTY_MINUTES(1800), ONE_HOUR(3600);

    private final int seconds;



}
