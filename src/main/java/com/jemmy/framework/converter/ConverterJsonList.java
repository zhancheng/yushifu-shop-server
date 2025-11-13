package com.jemmy.framework.converter;

import com.jemmy.framework.component.json.JemmyArray;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

@Converter
public class ConverterJsonList implements AttributeConverter<List<JemmyJson>, String> {
    @Override
    public String convertToDatabaseColumn(List<JemmyJson> meta) {
        if (ClassUtils.isBlank(meta)) {
            return null;
        }

        return JemmyArray.toJSONString(meta);
    }

    @Override
    public List<JemmyJson> convertToEntityAttribute(String dbData) {
        if (ClassUtils.isBlank(dbData)) {
            return null;
        }

        try {
            return JemmyArray.toJavaList(dbData, JemmyJson.class);
        } catch (Exception e) {
            return null;
        }
    }
}
