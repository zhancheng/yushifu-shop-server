package com.jemmy.framework.admin.authorization;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AdminAccountAuthorizationRepository extends JpaRepository<AdminAccountAuthorization> {

    List<AdminAccountAuthorization> findAllByAccountUuid(String accountUuid);

    AdminAccountAuthorization findByAccountUuidAndEntity(String accountUuid, String entity);

    @Transactional
    void deleteAllByAccountUuid(String accountUuid);

}
