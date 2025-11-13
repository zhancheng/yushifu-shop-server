package com.jemmy.shop.specification;

import com.jemmy.framework.utils.request.RequestTemplate;
import org.springframework.web.bind.annotation.RequestMethod;

public class GoodsSpecificationSelectRequest extends RequestTemplate {

    public GoodsSpecificationSelectRequest() {
        super("/goods/specification/select",  RequestMethod.GET);
    }

}
