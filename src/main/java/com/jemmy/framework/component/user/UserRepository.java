package com.jemmy.framework.component.user;

import com.jemmy.framework.component.user.authorization.Authorization;
import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;

@NoRepositoryBean
public interface UserRepository<U extends User> extends JpaRepository<U> {

    U findByUid(String uid);

    U findByPhone(String phone);

    Page<U> findAllByLogin(Boolean login, Pageable pageable);

    Boolean existsByPhone(String phone);

    U findByUsernameOrPhone(String username, String phone);

    @Query(value = "select COUNT(uuid) AS total from user where TO_DAYS(created_date) = TO_DAYS(NOW())", nativeQuery = true)
    Integer findTodayNewUsersNumber();

    @Query(value = "select COUNT(uuid) AS total from user where TO_DAYS(NOW()) - TO_DAYS(created_date) <= 1", nativeQuery = true)
    Integer findYesterdayNewUsersNumber();

    U findByAuthorizationIn(List<Authorization> authorization);
}
