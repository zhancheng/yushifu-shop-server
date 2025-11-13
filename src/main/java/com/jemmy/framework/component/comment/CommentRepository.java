package com.jemmy.framework.component.comment;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment> {

    @Query("select c from Comment c where c.source = ?1 and c.identifier = ?2 and c.checkStatus != 2")
    List<Comment> findAllBySourceAndIdentifier(String source, String identifier);

    @Query("select c from Comment c where c.source = ?1 and c.identifier = ?2 and c.checkStatus != 2")
    Page<Comment> findAllBySourceAndIdentifier(String source, String identifier, Pageable pageable);

    @Query(value = "select * from comment where source = ?1 and identifier = ?2 and check_status != 2 order by rand() limit 1", nativeQuery = true)
    Comment random(String source, String identifier);

    @Query(value = "select avg(score) from comment where source = ?1 and identifier = ?2 and check_status != 2", nativeQuery = true)
    BigDecimal average(String source, String identifier);
}
