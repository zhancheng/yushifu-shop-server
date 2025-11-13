package com.jemmy.shop.order;

import com.jemmy.framework.controller.JpaController;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GoodsItemController extends JpaController<GoodsItem, GoodsItemRepository> {
}
