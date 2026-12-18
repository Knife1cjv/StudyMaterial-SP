package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.MaterialCategory;

import java.util.List;

public interface MaterialCategoryService extends IService<MaterialCategory> {

    List<MaterialCategory> getTreeList();

    IPage<MaterialCategory> pageCategories(Integer page, Integer size);

    boolean addCategory(MaterialCategory category);

    boolean updateCategory(MaterialCategory category);

    boolean deleteCategory(Long id);
}
