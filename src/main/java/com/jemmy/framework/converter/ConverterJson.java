package com.jemmy.framework.converter;

import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.utils.ClassUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ConverterJson implements AttributeConverter<JemmyJson, String> {

    @Override
    public String convertToDatabaseColumn(JemmyJson meta) {
        if (ClassUtils.isBlank(meta)) {
            return null;
        }
        return JemmyJson.toJSONString(meta);
    }

    @Override
    public JemmyJson convertToEntityAttribute(String dbData) {
        if (ClassUtils.isBlank(dbData)) {
            return null;
        }
        return new JemmyJson(dbData);
    }

}