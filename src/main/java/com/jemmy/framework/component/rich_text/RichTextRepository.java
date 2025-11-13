package com.jemmy.framework.component.rich_text;

import com.jemmy.framework.controller.JpaRepository;

public interface RichTextRepository extends JpaRepository<RichText> {
    RichText findByIdentifier(String identifier);
}
