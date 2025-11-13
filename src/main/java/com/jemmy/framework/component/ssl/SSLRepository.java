package com.jemmy.framework.component.ssl;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SSLRepository extends JpaRepository<SSL> {

    @Query(value = """
            select * from ssl_certificate where deploy_date is not null and deploy_date <= CASE
            		WHEN valid = 0 THEN DATE_SUB(CURDATE(), INTERVAL 3 MONTH)
            		WHEN valid = 1 THEN DATE_SUB(CURDATE(), INTERVAL 1 YEAR)
            END""", nativeQuery = true)
    List<SSL> findAllAboutToExpire();

}
