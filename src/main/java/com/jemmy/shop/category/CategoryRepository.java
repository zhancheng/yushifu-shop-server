package com.jemmy.shop.category;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category> {

    @Query(value = "select * from category where parent_uuid is null and display_home = true order by sort limit 10", nativeQuery = true)
    List<Category> findAllDisplayHome();

}
