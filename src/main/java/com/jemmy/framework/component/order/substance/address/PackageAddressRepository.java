package com.jemmy.framework.component.order.substance.address;

import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.JpaRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PackageAddressRepository extends JpaRepository<PackageAddress> {

    @Query("select p from PackageAddress p where p.user = ?1 and p.backup = false")
    List<PackageAddress> findAllByUser(User user);

    PackageAddress findByUuidAndUser(String uuid, User user);

    @Transactional
    void deleteByUuidAndUserUuid(String uuid, String user);
}
