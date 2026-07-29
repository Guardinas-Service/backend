package com.guardians.domain.wargame.port;

import com.guardians.domain.wargame.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryPort {
    Optional<Category> findById(Long id);
    Optional<Category> findByName(String name);
    List<Category> findAll();
    Category save(Category category);
}
