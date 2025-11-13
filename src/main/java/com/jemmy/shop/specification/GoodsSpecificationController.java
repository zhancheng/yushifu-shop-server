package com.jemmy.shop.specification;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.result.Result;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@AutoAPI
public class GoodsSpecificationController extends JpaController<GoodsSpecification, GoodsSpecificationRepository> {

    public Result<List<GoodsSpecification>> findAllByUuids(List<String> uuids) {
        return Result.HTTP200(repository.findAllByUuidIn(uuids));
    }

    public void deleteByUuids(List<GoodsSpecification> goodsSpecificationList) {
        for (GoodsSpecification s:
                goodsSpecificationList) {
            if (ClassUtils.isBlank(s.getUuid())) {
                continue;
            }

            controller.delete(s.getUuid());
        }
    }
}
