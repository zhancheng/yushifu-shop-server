package com.jemmy.shop.specification;

import com.jemmy.framework.controller.JpaRepository;

import java.util.List;

public interface GoodsSpecificationRepository extends JpaRepository<GoodsSpecification> {

    List<GoodsSpecification> findAllByUuidIn(List<String> uuids);

}
