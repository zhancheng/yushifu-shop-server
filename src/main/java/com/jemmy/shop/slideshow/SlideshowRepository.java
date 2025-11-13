package com.jemmy.shop.slideshow;

import com.jemmy.framework.controller.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SlideshowRepository extends JpaRepository<Slideshow> {

    @Query("select s from Slideshow s where s.type = ?1 and s.enable = true")
    Slideshow findByType(SlideshowType type);

    @Query("select s from Slideshow s where s.type in ?1 and s.enable = true")
    List<Slideshow> findByTypeIn(List<SlideshowType> types);

}
