package com.jemmy.shop.order;

import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterJsonList;
import com.jemmy.framework.converter.ConverterStringList;
import com.jemmy.framework.utils.value.StringListValue;
import com.jemmy.shop.goods.Goods;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import java.util.List;

@Getter
@Setter
@Entity
public class GoodsItem extends EntityKey {

    @ManyToOne
    private ResourceImage cover;

    @ManyToOne
    private Goods goods;

    // 商品名称
    private String title;

    // 实付价格
    private Integer price;

    // 总价
    private Integer totalPrice;

    // 规格
    @Convert(converter = ConverterJsonList.class)
    private List<JemmyJson> specification;

    // 数量
    private Integer quantity;

}
