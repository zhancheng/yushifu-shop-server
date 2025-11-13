package com.jemmy.framework.component.user.notification;

import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.converter.ConverterJson;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Notification extends EntityKey {

    private String userUuid;

    private NotificationType type;

    private String content;

    @Convert(converter = ConverterJson.class)
    private JemmyJson param;

    @FieldAttr("消息状态")
    @SelectField(fixed = { "未读", "已读" })
    private int readStatus = 0;

    public Notification() {}

    public static void info(String userUuid, String content) {
        Notification.of(userUuid, NotificationType.INFO, content, null).save();
    }

    public static void info(String userUuid, String content, JemmyJson param) {
        Notification.of(userUuid, NotificationType.INFO, content, param).save();
    }

    public static void send(NotificationType type, String userUuid, String content, JemmyJson param) {
        Notification.of(userUuid, type, content, param).save();
    }

    public static Notification of(String userUuid, NotificationType type, String content, JemmyJson param) {
        Notification notification = new Notification();
        notification.userUuid = userUuid;
        notification.type = type;
        notification.content = content;
        notification.param = param;
        return notification;
    }
}
