package com.blog.service;

import com.blog.entity.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> listAll();
    Optional<Category> findById(Integer id);
    Category save(Category category);
    void delete(Integer id);
    boolean existsByName(String name);
    long count();
}
