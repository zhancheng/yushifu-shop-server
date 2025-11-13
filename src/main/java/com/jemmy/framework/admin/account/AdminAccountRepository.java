package com.jemmy.framework.admin.account;

import com.jemmy.framework.component.password.Password;
import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AdminAccountRepository extends JpaRepository<AdminAccount> {
    AdminAccount findByUsername(String username);

    Boolean existsByUsername(String username);

    @Query("select a.password from AdminAccount a where a.uuid = ?1")
    Password findPasswordByUuid(String uuid);

    @Query("select a.grade from AdminAccount a where a.uuid = ?1")
    Integer findGradeByUuid(String uuid);
}
