package com.jemmy.framework.utils;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;

import java.beans.PropertyDescriptor;

public class JemmyBeanUtil extends BeanUtils {

    public static void copyBeanNotNull2Bean(Object dataBean, Object toBean) {
        PropertyDescriptor[] origDescriptors = PropertyUtils.getPropertyDescriptors(dataBean);

        for (PropertyDescriptor origDescriptor : origDescriptors) {
            String name = origDescriptor.getName();
            if (!"class".equals(name) && PropertyUtils.isReadable(dataBean, name) && PropertyUtils.isWriteable(toBean, name)) {
                try {
                    Object value = PropertyUtils.getSimpleProperty(dataBean, name);
                    if (value != null) {
                        copyProperty(toBean, name, value);
                    }
                } catch (IllegalArgumentException var6) {
                } catch (Exception var7) {
                }
            }
        }

    }

}
