package com.jemmy.shop.label;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LabelRepository extends JpaRepository<Label> {

    @Query("select l from Label l where l.backup = false and l.enable = true order by l.sort asc")
    List<Label> findAllToSort();

}
