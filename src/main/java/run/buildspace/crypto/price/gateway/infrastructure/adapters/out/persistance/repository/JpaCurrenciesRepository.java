package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository.entity.CurrencyEntity;

public interface JpaCurrenciesRepository extends JpaRepository<CurrencyEntity, String> {

    @Query(value = "SELECT * FROM CURRENCIES WHERE SEARCH_VECTOR @@ to_tsquery('english', replace(trim(:searchTerm), ' ', ' & ') || ':*') ORDER BY :#{#pageable.sort} LIMIT :#{#pageable.pageSize} OFFSET :#{#pageable.offset} ",
            countQuery = "SELECT COUNT(*) FROM CURRENCIES WHERE SEARCH_VECTOR @@ to_tsquery('english', replace(trim(:searchTerm), ' ', ' & ') || ':*')", nativeQuery = true)
    Page<CurrencyEntity> findBySearchTerm(String searchTerm, Pageable pageable);
}
