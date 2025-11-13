package com.jemmy.framework.component.comment;

import com.jemmy.framework.annotation.EntityAttr;
import com.jemmy.framework.annotation.FieldAttr;
import com.jemmy.framework.auto.api.WebFilterMethod;
import com.jemmy.framework.auto.api.annotation.WebFilter;
import com.jemmy.framework.auto.page.annotation.field.TableAttr;
import com.jemmy.framework.auto.page.type.select.SelectField;
import com.jemmy.framework.component.comment.praise.Praise;
import com.jemmy.framework.component.resources.image.ResourceImage;
import com.jemmy.framework.component.resources.video.ResourceVideo;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@EntityAttr("评论")
public class Comment extends EntityKey {

    @FieldAttr("用户")
    @ManyToOne
    private User user;

    @FieldAttr("内容")
    @TableAttr(width = 500)
    @Column(columnDefinition = "text")
    private String content;

    @FieldAttr("图片")
    @OneToMany
    private List<ResourceImage> photos;

    @FieldAttr("视频")
    @OneToOne
    private ResourceVideo video;

    @FieldAttr("来源")
    private String source;

    @FieldAttr("ID")
    private String identifier;

    @WebFilter(filter = WebFilterMethod.LENGTH)
    @OneToMany
    @TableAttr(disable = true)
    private List<Praise> praises;

    @FieldAttr("是否点赞")
    @Transient
    @TableAttr(disable = true)
    private Boolean isPraise;

    @FieldAttr("评分")
    private Integer score;

    @FieldAttr("审核状态")
    @SelectField(fixed = {"未审核", "审核通过", "审核不通过"})
    private Integer checkStatus = 0;

    @TableAttr(disable = true)
    @FieldAttr("额外数据")
    @Column(columnDefinition = "text")
    private String extra;

}
