package com.jemmy.framework.component.user.notification;

import com.jemmy.framework.controller.JpaRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface NotificationRepository extends JpaRepository<Notification> {

    Page<Notification> findAllByUserUuid(String userUuid, Pageable pageable);

    @Transactional
    @Modifying
    @Query("update Notification n set n.readStatus = ?1 where n.uuid = ?2 and n.userUuid = ?3")
    void updateReadStatus(Integer readStatus, String uuid, String userUuid);

    @Query("select count(n) > 0 from Notification n where n.userUuid = ?1 and n.readStatus = 0")
    boolean findUnreadCount(String userUuid);

}
