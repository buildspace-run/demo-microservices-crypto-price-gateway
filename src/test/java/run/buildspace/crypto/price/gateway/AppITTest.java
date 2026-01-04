package run.buildspace.crypto.price.gateway;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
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

/**
 * End-to-end integration tests using Testcontainers and MockWebServer.
 * Tests verify the complete application flow from message reception to data persistence.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@Sql("/test-data/currencies.sql")
@Sql(value = "/test-data/clean-currencies.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class AppITTest {


    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine").withDatabaseName("test").withUsername("test").withPassword("test");

    private final TestRestTemplate restTemplate;

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    AppITTest(JdbcTemplate jdbcTemplate, TestRestTemplate restTemplate) {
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
        assertNotNull(jdbcTemplate, "JdbcTemplate should be initialized");
        assertEquals(1, jdbcTemplate.queryForObject("SELECT 1", Integer.class), "Database should be accessible");
    }

    @Test
    void defaultSearchTest(){
        ResponseEntity<String> response = restTemplate.getForEntity("/currencies", String.class);
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5, json.read("$._embedded.currencyList.length()", Integer.class), "Should return 5 elements");
        assertEquals(5, json.read("$.page.totalElements", Integer.class), "There are 5 elements in database");
        assertEquals(50, json.read("$.page.size", Integer.class), "Pagination should be 50 by default");
        assertEquals(1, json.read("$._links.length()", Integer.class), "Shouldn't be more pages");
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?page=0&size=50"), "Should be page cero");
    }
    @Test
    void firstPaginationTest(){
        ResponseEntity<String> response = restTemplate.getForEntity("/currencies?size=2", String.class);
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, json.read("$._embedded.currencyList.length()", Integer.class), "Should return 2 element");
        assertEquals(5, json.read("$.page.totalElements", Integer.class), "There are 5 elements in database");
        assertEquals(2, json.read("$.page.size", Integer.class), "It must return 2 elements");
        assertEquals(3, json.read("$.page.totalPages", Integer.class), "There are 5 elements distributed in 3 pages");
        assertEquals(0, json.read("$.page.number", Integer.class), "Current page is cero");
        assertTrue(json.read("$._links.first.href", String.class).contains("currencies?page=0&size=2"), "Should reference page cero.");
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?page=0&size=2"), "Should reference page cero.");
        assertTrue(json.read("$._links.next.href", String.class).contains("currencies?page=1&size=2"), "Should reference page one.");
        assertTrue(json.read("$._links.last.href", String.class).contains("currencies?page=2&size=2"), "Last page should reference page two.");
    }

    @Test
    void secondPaginationTest(){
        ResponseEntity<String> response = restTemplate.getForEntity("/currencies?page=1&size=2", String.class);
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, json.read("$._embedded.currencyList.length()", Integer.class), "Should return 2 element");
        assertEquals(5, json.read("$.page.totalElements", Integer.class), "There are 5 elements in database");
        assertEquals(2, json.read("$.page.size", Integer.class), "It must return 2 elements");
        assertEquals(3, json.read("$.page.totalPages", Integer.class), "There are 5 elements distributed in 3 pages");
        assertEquals(1, json.read("$.page.number", Integer.class), "Current page is one");
        assertTrue(json.read("$._links.first.href", String.class).contains("currencies?page=0&size=2"), "Should reference page cero");
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?page=1&size=2"), "Should reference page one");
        assertTrue(json.read("$._links.next.href", String.class).contains("currencies?page=2&size=2"), "Should reference page two");
        assertTrue(json.read("$._links.last.href", String.class).contains("currencies?page=2&size=2"), "Last page should reference page two");
    }

    @Test
    void filterCurrencySymbolTest() {
        ResponseEntity<String> response = restTemplate.getForEntity("/currencies?searchTerm=BTC", String.class);
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, json.read("$._embedded.currencyList.length()", Integer.class), "Should return 1 element");
        assertEquals(1, json.read("$.page.totalElements", Integer.class), "There is 1 element in database");
        assertEquals(50, json.read("$.page.size", Integer.class), "Pagination should be 50 by default");
    }

    @Test
    void filterCurrencyPartialNameTest() {
        ResponseEntity<String> response = restTemplate.getForEntity("/currencies?searchTerm=lit", String.class);
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, json.read("$._embedded.currencyList.length()", Integer.class), "Should return 1 element");
        assertEquals(1, json.read("$.page.totalElements", Integer.class), "There is 1 element in database");
        assertEquals(50, json.read("$.page.size", Integer.class), "Pagination should be 50 by default");
    }

    @Test
    void noDataTest(){
        ResponseEntity<String> response = restTemplate.getForEntity("/currencies?searchTerm=XXXXX", String.class);
        DocumentContext json = JsonPath.parse(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(0, json.read("$.page.totalElements", Integer.class), "There are 5 elements in database");
        assertEquals(50, json.read("$.page.size", Integer.class), "Pagination should be 50 by default");
        assertEquals(1, json.read("$._links.length()", Integer.class), "Shouldn't be more pages");
        assertTrue(json.read("$._links.self.href", String.class).contains("currencies?searchTerm=XXXXX&page=0&size=50"), "Should be page cero");
    }


}