package com.jemmy.framework.component.domain;

import com.jemmy.framework.controller.JpaRepository;

public interface DomainRepository extends JpaRepository<Domain> {

    Domain findByHost(String host);

}
