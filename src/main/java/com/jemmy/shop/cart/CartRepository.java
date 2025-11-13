package com.jemmy.shop.cart;

import com.jemmy.framework.user.User;
import com.jemmy.framework.controller.JpaRepository;
import com.jemmy.shop.goods.Goods;
import com.jemmy.shop.specification.GoodsSpecification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart> {

    @Query("select c from Cart c where c.user = ?1 and c.state = 1")
    List<Cart> findAllByUser(User user);

    @Modifying
    @Transactional
    @Query("update Cart c set c.state = 2 where c.goods = ?1")
    void updateFailureByGoods(Goods goods);

    @Transactional
    void deleteByUserAndUuid(User user, String uuid);

    @Transactional
    void deleteByUserAndGoodsUuidIn(User user, List<String> uuids);

    Cart findByUuidAndUser(String uuid, User user);

    Cart findByUserAndGoods(User user, Goods goods);

    Cart findByUserAndGoodsAndStateAndSpecificationsIsIn(User user, Goods goods, Integer state, List<GoodsSpecification> specification);

    Boolean existsByGoodsAndStateAndSpecificationsIsIn(Goods goods, Integer state, List<GoodsSpecification> specification);

    @Query("select c.goods.uuid, c.quantity from Cart c where c.user = ?1 and c.state = 1")
    List<Object[]> findUuidAndQuantityByUser(User user);

    @Modifying
    @Transactional
    @Query("update Cart c set c.selected = ?1 where c.uuid = ?2 and c.user = ?3")
    void updateSelectedByUuidAndUser(Boolean selected, String uuid, User user);

    @Query("select count(c) from Cart c where c.user = ?1 and c.state = 1")
    Integer countByUser(User user);
}
