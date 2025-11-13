package com.jemmy.framework.component.order.substance;

import com.jemmy.framework.component.order.OrderRepository;
import com.jemmy.framework.component.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;

@NoRepositoryBean
public interface SubstanceOrderRepository<E extends SubstanceOrder<U>, U extends User> extends OrderRepository<E, U> {

    Page<E> findAllByUserAndStatusNotAndPaymentStatusAndTransportStatusIsIn(User user, Integer status, Integer paymentStatus, List<String> transportStatus,
                                                                                         Pageable pageable);

    Page<E> findAllByStatusNotAndPaymentStatusAndTransportStatusIsIn(Integer status, Integer paymentStatus, List<String> transportStatus,
                                                                            Pageable pageable);

    Page<E> findAllByStatusNotAndPaymentStatusAndTransportStatus(Integer status, Integer paymentStatus, String transportStatus, Pageable pageable);

    Page<E> findAllByStatusNotAndPaymentStatus(Integer status, Integer paymentStatus, Pageable pageable);
}
