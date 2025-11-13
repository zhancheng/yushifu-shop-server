package com.jemmy.framework.controller;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.field.CreateAttr;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.registrar.ControllerRegistrar;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@Setter
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class EntityKey {

//    @Field
//    @Column(name = "id", columnDefinition = "bigint(20) not null UNIQUE key auto_increment")
//    @TableAttr(width = 60, sort = true, sequence = 99)
//    @FieldAttr("ID")
//    @CreateAttr(display = false)
//    private Long id;

    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "uuid")
    @Column(name = "uuid", length = 32)
    @TableAttr(disable = true)
    @CreateAttr(disable = true)
    @FieldAttr(value = "UUID", search = true, modify = false)
    private String uuid;

    @CreateAttr(disable = true)
    @Column(updatable=false)
    @CreatedDate
    @FieldAttr(value = "创建日期", modify = false)
    @TableAttr(width = 250)
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createdDate;

    @CreateAttr(disable = true)
    @LastModifiedDate
    @FieldAttr(value = "修改日期", modify = false)
    @TableAttr(width = 250)
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date modifiedDate;

    @CreateAttr(disable = true)
    @FieldAttr(value = "状态值", filter = true, modify = false)
    @SelectField(fixed = { "0:未知", "1:正常", "3:禁用", "4:已删除" })
    private Integer status = 1;

    @WebFilter
    @FieldAttr(value = "备份数据", modify = false)
    @CreateAttr(disable = true)
    @TableAttr(disable = true)
    private Boolean backup = false;

    @WebFilter
    @FieldAttr(value = "原始数据UUID", modify = false)
    @CreateAttr(disable = true)
    @TableAttr(disable = true)
    private String original;

    public void setStatus(Integer status) {
        this.status = status == null ? 1 : status;
    }

//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }

    @JsonIgnore
    public <E extends EntityKey, C extends JpaController<E, ?>> C getController() {
        return ControllerRegistrar.get(this.getClass());
    }

    public <E extends EntityKey, C extends JpaController<E, ?>> E save() {
        this.<E, C>getController().controller.save((E) this).throwout();
        return (E) this;
    }
}
