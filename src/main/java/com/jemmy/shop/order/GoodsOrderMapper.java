package com.jemmy.shop.order;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper
public interface GoodsOrderMapper {

    GoodsOrder findByUuidAndUserUuid(String uuid, String userUuid);

    List<GoodsOrder> findAllByUserToPage(String userUuid, Integer page, Integer pageSize, String type);

    Long countAllByUser(String userUuid, String type);

    List<GoodsOrder> findAllToPage(Integer page, Integer pageSize);

    List<GoodsOrder> findAllTodosToPage(Integer page, Integer pageSize, String search);

    Long countAllTodos();

    Long countAll();

}
