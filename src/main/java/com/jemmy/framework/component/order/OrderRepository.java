package com.jemmy.framework.component.order;

import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;

@NoRepositoryBean
public interface OrderRepository<E extends Order<U>, U extends User> extends JpaRepository<E> {

    E findByUuidAndUser(String uuid, U user);

    Page<E> findAllByUserAndStatusNot(U user, Pageable pageable, Integer status);

    Page<E> findAllByUserAndStatusNotAndPaymentStatus(U user, Pageable pageable, Integer status, Integer paymentStatus);

    List<E> findAllByPaymentStatus(Integer paymentStatus);
}
