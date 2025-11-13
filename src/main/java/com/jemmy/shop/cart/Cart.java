package com.jemmy.shop.cart;

import com.jemmy.framework.user.User;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.shop.goods.Goods;
import com.jemmy.shop.specification.GoodsSpecification;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Cart extends EntityKey {

    @Column(name = "id", columnDefinition = "bigint(20) not null UNIQUE key auto_increment")
    private Long id;

    @ManyToOne
    private Goods goods;

    @ManyToMany
    private List<GoodsSpecification> specifications;

    @ManyToOne
    private User user;

    private Integer quantity;

    // 1:正常 2:失效
    private Integer state = 1;

    private boolean selected = true;
}
