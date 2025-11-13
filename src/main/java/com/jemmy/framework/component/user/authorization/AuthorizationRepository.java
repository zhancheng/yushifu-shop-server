package com.jemmy.framework.component.user.authorization;

import com.jemmy.framework.controller.JpaRepository;

public interface AuthorizationRepository extends JpaRepository<Authorization> {

    Authorization findByEntityAndNameAndValue(String entity, String name, String value);
}
