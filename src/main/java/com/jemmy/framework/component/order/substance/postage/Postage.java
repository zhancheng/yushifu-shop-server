package com.jemmy.framework.component.order.substance.postage;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.config.AutoConfig;
import com.jemmy.framework.auto.config.MenuType;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.FieldType;
import com.jemmy.framework.auto.page.type.select.SelectField;
import jakarta.persistence.OneToMany;

import java.util.List;

@AutoConfig(value = "运费规则", menu = MenuType.DATA, menus = "订单管理", authority = "Postage")
public class Postage {

    @SelectField(variable = Provinces.class)
    @FieldAttr(value = "发货省份", required = true)
    private String province;

    @FieldAttr(type = FieldType.Price, value = "首重价格（1Kg）", required = true)
    private Integer price;

    @FieldAttr(type = FieldType.Price, value = "续重价格（1Kg）", required = true)
    private Integer increasePrice;

    @TableAttr(disable = true)
    @OneToMany
    @FieldAttr("偏远地区")
    private List<PostageItem> items;

    @SelectField(variable = Provinces.class)
    @FieldAttr("不发货省份")
    private List<String> exclude;

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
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

    public List<PostageItem> getItems() {
        return items;
    }

    public void setItems(List<PostageItem> items) {
        this.items = items;
    }

    public List<String> getExclude() {
        return exclude;
    }

    public void setExclude(List<String> exclude) {
        this.exclude = exclude;
    }
}
