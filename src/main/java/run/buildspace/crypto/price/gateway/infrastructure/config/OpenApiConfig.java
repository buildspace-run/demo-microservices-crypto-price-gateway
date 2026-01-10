package run.buildspace.crypto.price.gateway.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cryptoPriceGatewayOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Crypto Price Gateway API")
                        .description("API for querying and streaming cryptocurrency prices")
                        .version("1.0.0"));
    }
}
