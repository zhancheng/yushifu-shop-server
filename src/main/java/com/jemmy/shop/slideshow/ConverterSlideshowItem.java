package com.jemmy.shop.slideshow;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

@Converter
public class ConverterSlideshowItem implements AttributeConverter<List<SlideshowItem>, String> {
    @Override
    public String convertToDatabaseColumn(List<SlideshowItem> meta) {
        if (ClassUtils.isBlank(meta)) {
            return null;
        }
        return JemmyArray.toJSONString(meta);
    }

    @Override
    public List<SlideshowItem> convertToEntityAttribute(String dbData) {
        if (ClassUtils.isBlank(dbData)) {
            return null;
        }
        return JemmyArray.toJemmyArray(dbData).toJavaList(SlideshowItem.class);
    }
}
