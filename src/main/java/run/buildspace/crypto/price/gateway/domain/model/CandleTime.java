package run.buildspace.crypto.price.gateway.domain.model;

import lombok.Builder;
import run.buildspace.crypto.price.gateway.domain.exceptions.MandatoryParameterException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record CandleTime(LocalDateTime time, BigDecimal openPrice, BigDecimal highPrice, BigDecimal lowPrice, BigDecimal closePrice, Long volume) implements Serializable {
    public CandleTime {
        validate("time", time);
        validate("openPrice", openPrice);
        validate("highPrice", highPrice);
        validate("lowPrice", lowPrice);
        validate("closePrice", closePrice);
        validate("volume", volume);
    }

    private void validate(String field, Object value) {
        if (value == null) {
            throw new MandatoryParameterException(field + " must be informed");
        }
    }



    public static CandleTimeBuilder builder() {
        return new CandleTimeBuilder();
    }

    public static class CandleTimeBuilder {
        private LocalDateTime time;
        private BigDecimal openPrice;
        private BigDecimal highPrice;
        private BigDecimal lowPrice;
        private BigDecimal closePrice;
        private Long volume;

        CandleTimeBuilder() {
        }

        public CandleTimeBuilder time(LocalDateTime time) {
            this.time = time;
            return this;
        }

        public CandleTimeBuilder openPrice(BigDecimal openPrice) {
            this.openPrice = openPrice;
            return this;
        }

        public CandleTimeBuilder highPrice(BigDecimal highPrice) {
            this.highPrice = highPrice;
            return this;
        }

        public CandleTimeBuilder lowPrice(BigDecimal lowPrice) {
            this.lowPrice = lowPrice;
            return this;
        }

        public CandleTimeBuilder closePrice(BigDecimal closePrice) {
            this.closePrice = closePrice;
            return this;
        }

        public CandleTimeBuilder volume(Long volume) {
            this.volume = volume;
            return this;
        }

        public CandleTime build() {
            return new CandleTime(time, openPrice, highPrice, lowPrice, closePrice, volume);
        }
    }
}
