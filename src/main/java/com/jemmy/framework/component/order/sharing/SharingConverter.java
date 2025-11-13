package com.jemmy.framework.component.order.sharing;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.weixin.wxpay.entity.Sharing;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

@Converter
public class SharingConverter implements AttributeConverter<List<Sharing>, String> {
    @Override
    public String convertToDatabaseColumn(List<Sharing> meta) {
        if (ClassUtils.isBlank(meta)) {
            return null;
        }

        return JemmyArray.toJSONString(meta);
    }

    @Override
    public List<Sharing> convertToEntityAttribute(String dbData) {
        if (ClassUtils.isBlank(dbData)) {
            return null;
        }
        return JemmyArray.toJavaList(dbData, Sharing.class);
    }
}
