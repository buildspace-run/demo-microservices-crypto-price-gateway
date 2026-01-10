package run.buildspace.crypto.price.gateway;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@Sql("/test-data/crypto-currencies.sql")
@Sql(value = "/test-data/clean-crypto-currencies.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class AppCryptoCurrenciesITTest {


    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine").withDatabaseName("test").withUsername("test").withPassword("test");

    private final TestRestTemplate restTemplate;

    private final JdbcTemplate jdbcTemplate;

    @LocalServerPort
    private int serverPort;

    @Autowired
    AppCryptoCurrenciesITTest(JdbcTemplate jdbcTemplate, TestRestTemplate restTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.restTemplate = restTemplate;
    }


    @DynamicPropertySource
    static void configureDynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }


    @Test
    void loadApplicationContextTest() {
        assertNotNull(jdbcTemplate);
        assertEquals(1, jdbcTemplate.queryForObject("SELECT 1", Integer.class));
    }

    @Test
    void cryptoCurrenciesDefaultSearchTest() {
        //when
        ResponseEntity<String> response = restTemplate.getForEntity("/crypto-currencies", String.class);

        //then
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5, json.read("$._embedded.cryptoCurrencyList.length()", Integer.class));
        assertEquals(5, json.read("$.page.totalElements", Integer.class));
        assertEquals(50, json.read("$.page.size", Integer.class));
        assertEquals(1, json.read("$._links.length()", Integer.class));
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?page=0&size=50"));
    }

    @Test
    void cryptoCurrenciesFirstPaginationTest() {
        //when
        ResponseEntity<String> response = restTemplate.getForEntity("/crypto-currencies?size=2", String.class);

        //then
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, json.read("$._embedded.cryptoCurrencyList.length()", Integer.class));
        assertEquals(5, json.read("$.page.totalElements", Integer.class));
        assertEquals(2, json.read("$.page.size", Integer.class));
        assertEquals(3, json.read("$.page.totalPages", Integer.class));
        assertEquals(0, json.read("$.page.number", Integer.class));
        assertTrue(json.read("$._links.first.href", String.class).contains("currencies?page=0&size=2"));
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?page=0&size=2"));
        assertTrue(json.read("$._links.next.href", String.class).contains("currencies?page=1&size=2"));
        assertTrue(json.read("$._links.last.href", String.class).contains("currencies?page=2&size=2"));
    }

    @Test
    void cryptoCurrenciesSecondPaginationTest() {
        //when
        ResponseEntity<String> response = restTemplate.getForEntity("/crypto-currencies?page=1&size=2", String.class);

        //then
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, json.read("$._embedded.cryptoCurrencyList.length()", Integer.class));
        assertEquals(5, json.read("$.page.totalElements", Integer.class));
        assertEquals(2, json.read("$.page.size", Integer.class));
        assertEquals(3, json.read("$.page.totalPages", Integer.class));
        assertEquals(1, json.read("$.page.number", Integer.class));
        assertTrue(json.read("$._links.first.href", String.class).contains("currencies?page=0&size=2"));
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?page=1&size=2"));
        assertTrue(json.read("$._links.next.href", String.class).contains("currencies?page=2&size=2"));
        assertTrue(json.read("$._links.last.href", String.class).contains("currencies?page=2&size=2"));
    }

    @Test
    void cryptoCurrenciesFilterCurrencySymbolTest() {
        //when
        ResponseEntity<String> response = restTemplate.getForEntity("/crypto-currencies?searchTerm=BTC", String.class);

        //then
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, json.read("$._embedded.cryptoCurrencyList.length()", Integer.class));
        assertEquals(1, json.read("$.page.totalElements", Integer.class));
        assertEquals(50, json.read("$.page.size", Integer.class));
    }

    @Test
    void cryptoCurrenciesFilterCurrencyPartialNameTest() {
        //when
        ResponseEntity<String> response = restTemplate.getForEntity("/crypto-currencies?searchTerm=lit", String.class);

        //then
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, json.read("$._embedded.cryptoCurrencyList.length()", Integer.class));
        assertEquals(1, json.read("$.page.totalElements", Integer.class));
        assertEquals(50, json.read("$.page.size", Integer.class));
    }

    @Test
    void cryptoCurrenciesNoDataTest() {
        //when
        ResponseEntity<String> response = restTemplate.getForEntity("/crypto-currencies?searchTerm=XXXXX", String.class);

        //then
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(0, json.read("$.page.totalElements", Integer.class));
        assertEquals(50, json.read("$.page.size", Integer.class));
        assertEquals(1, json.read("$._links.length()", Integer.class));
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?searchTerm=XXXXX&page=0&size=50"));
    }
}