package com.jemmy.framework.converter;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

@Converter
public class ConverterList implements AttributeConverter<Object, String> {
    @Override
    public String convertToDatabaseColumn(Object meta) {
        if (ClassUtils.isBlank(meta)) {
            return null;
        }

        return JemmyArray.toJSONString(meta);
    }

    @Override
    public List<Object> convertToEntityAttribute(String dbData) {
        if (ClassUtils.isBlank(dbData)) {
            return null;
        }
        return JemmyArray.toJemmyArray(dbData).toJavaList();
    }
}
