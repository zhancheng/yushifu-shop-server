package com.jemmy.framework.component.promote;

import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PromoteRepository extends JpaRepository<Promote> {
    Promote findByPromoter(User promoter);

    @Query("select p.totalCommission from Promote p where p.promoter = ?1")
    Integer findTotalCommissionByUser(User user);
}
