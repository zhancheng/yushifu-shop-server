package com.jemmy.framework.component.language;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface LanguageRepository extends JpaRepository<Language> {

    @Query("select l.uuid as uuid, l.align as align, l.name as name from Language l")
    List<Map<String, Object>> findAllInfo();

}
