package com.jemmy.shop.goods;

import com.jemmy.shop.label.Label;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

@Mapper
public interface GoodsMapper {

    List<Goods> findAllByLabelsInToPage(List<String> labelsUuidList, Integer page, Integer pageSize);

    Long countAllByLabelsInToPage(List<String> labelsUuidList);

    List<Goods> findAllToPage(Integer page, Integer pageSize, String categoryUuid, String search);

    Long countAllToPage(String categoryUuid, String search);

    List<Goods> findPortionToPoints();

}
