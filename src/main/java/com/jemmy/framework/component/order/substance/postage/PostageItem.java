package com.jemmy.framework.component.order.substance.postage;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.converter.ConverterStringList;
import jakarta.persistence.Convert;

import java.util.List;

public class PostageItem {

    @FieldAttr(value = "地区")
    @SelectField(variable = Provinces.class)
    @Convert(converter = ConverterStringList.class)
    private List<String> area;

    @FieldAttr(type = FieldType.Price, value = "首重价格（1Kg）")
    private Integer price;

    @FieldAttr(type = FieldType.Price, value = "续重价格（1Kg）")
    private Integer increasePrice;

    public List<String> getArea() {
        return area;
    }

    public void setArea(List<String> area) {
        this.area = area;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getIncreasePrice() {
        return increasePrice;
    }

    public void setIncreasePrice(Integer increasePrice) {
        this.increasePrice = increasePrice;
    }
}
