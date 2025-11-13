package com.jemmy.framework.component.resources;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface ResourceRepository<T extends Resource> extends JpaRepository<T> {

    T findByTrace(String trace);

}
