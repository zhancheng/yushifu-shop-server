package com.jemmy.framework.component.comment.praise;

import com.jemmy.framework.component.comment.Comment;
import com.jemmy.framework.component.user.User;
import com.jemmy.framework.controller.JpaRepository;

public interface PraiseRepository extends JpaRepository<Praise> {

    Boolean existsByUserAndComment(User user, Comment comment);

    void deleteByUserAndComment(User user, Comment comment);

}
