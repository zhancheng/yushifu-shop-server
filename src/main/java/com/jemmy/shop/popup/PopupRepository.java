package com.jemmy.shop.popup;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PopupRepository extends JpaRepository<Popup> {

    @Query(value = "select * from popup where enable = true and (start_date is null or DATE(start_date) <= NOW()) and (end_date is null or DATE(end_date) > NOW()) order by id desc limit 1", nativeQuery = true)
    Popup findNewest();

    @Query(value = "select * from popup where enable = true and id > ?1 and (start_date is null or DATE(start_date) <= NOW()) and (end_date is null or DATE(end_date) > NOW()) order by id desc limit 1", nativeQuery = true)
    Popup findNewest(Long id);

}
