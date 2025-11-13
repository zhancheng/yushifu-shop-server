package com.jemmy.framework.component.comment.praise;

import com.jemmy.framework.component.comment.Comment;
import com.jemmy.framework.controller.EntityKey;
import com.jemmy.framework.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class Praise extends EntityKey {

    @ManyToOne
    private User user;

    @ManyToOne
    private Comment comment;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Comment getComment() {
        return comment;
    }

    public void setComment(Comment comment) {
        this.comment = comment;
    }
}
