package com.jemmy.framework.component.user.sign_in;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SignInRepository extends JpaRepository<SignIn> {

    @Query(value = "select COUNT(*) from sign_in where user_entity = ?1 and user_uuid = ?2 and DATE(created_date) = CURDATE()", nativeQuery = true)
    Integer getCountToday(String userEntity, String userUuid);

//    @Query(value = "WITH ranked AS (SELECT user_uuid, created_date, ROW_NUMBER() OVER (PARTITION BY user_uuid ORDER BY created_date DESC) AS rn, DATEDIFF(CURDATE(), created_date) AS diff FROM sign_in) SELECT COUNT(*) AS streak_days FROM ranked WHERE diff = rn - 1 AND user_entity = ?1 AND user_uuid = ?2;", nativeQuery = true)
//    Integer countContinuity(String userEntity, String userUuid);

}
