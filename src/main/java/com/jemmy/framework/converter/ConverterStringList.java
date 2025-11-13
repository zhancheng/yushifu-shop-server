package com.jemmy.framework.converter;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

@Converter
public class ConverterStringList implements AttributeConverter<List<String>, String> {
    @Override
    public String convertToDatabaseColumn(List<String> meta) {
        if (ClassUtils.isBlank(meta)) {
            return null;
        }

        return JemmyArray.toJSONString(meta);
    }

    @Override
    public List<String> convertToEntityAttribute(String dbData) {
        if (ClassUtils.isBlank(dbData)) {
            return null;
        }

        return JemmyArray.toJavaList(dbData);
    }
}
