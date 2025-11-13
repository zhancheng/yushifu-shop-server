package com.jemmy.shop.goods;

import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.JpaRepository;
import com.jemmy.shop.category.Category;
import com.jemmy.shop.label.Label;
import com.jemmy.shop.specification.GoodsSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface GoodsRepository extends JpaRepository<Goods> {

    @Query("select g from Goods g where g.category = ?1 and g.state = 1")
    Page<Goods> findAllByCategory(Category category, Pageable pageable);

    @Query("select g from Goods g where g.title like %?1% and g.state = 1")
    Page<Goods> findAllByTitleLike(String title, Pageable pageable);

    @Query(value = "select *, (select count(1) from cart where goods_uuid = g.uuid) as crat from goods g", nativeQuery = true)
    Page<Map<String, Object>> findAllToPage(User user, Pageable pageable);

    @Query("select g.specifications from Goods g where g.uuid = ?1")
    List<GoodsSpecification> findAllSpecificationByUuid(String uuid);
}
