package com.jemmy.shop.category;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper {

    List<Category> findAllDisplayHome();

    List<Category> findAll();

    List<Category> findAllByParentUuid(String parentUuid);
}
