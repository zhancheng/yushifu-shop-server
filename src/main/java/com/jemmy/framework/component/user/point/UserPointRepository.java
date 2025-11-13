package com.jemmy.framework.component.user.point;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface UserPointRepository extends JpaRepository<UserPoint> {

    @Query("select sum(p.point) from UserPoint p where p.userEntity = ?1 and p.userUuid = ?2 and p.point > 0")
    BigDecimal getTotalPoints(String userEntity, String userUuid);

}
