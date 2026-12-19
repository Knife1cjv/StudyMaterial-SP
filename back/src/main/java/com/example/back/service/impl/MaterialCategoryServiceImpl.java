package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.MaterialCategory;
import com.exam.mapper.MaterialCategoryMapper;
import com.exam.service.MaterialCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialCategoryServiceImpl extends ServiceImpl<MaterialCategoryMapper, MaterialCategory> implements MaterialCategoryService {

    @Autowired
    private MaterialCategoryMapper categoryMapper;

    @Override
    public IPage<MaterialCategory> pageCategories(Integer page, Integer size) {
        LambdaQueryWrapper<MaterialCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MaterialCategory::getSortOrder).orderByAsc(MaterialCategory::getId);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public List<MaterialCategory> getTreeList() {
        LambdaQueryWrapper<MaterialCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialCategory::getStatus, 1)
               .orderByAsc(MaterialCategory::getSortOrder);
        List<MaterialCategory> all = list(wrapper);
        return buildTree(all, 0L);
    }

    private List<MaterialCategory> buildTree(List<MaterialCategory> all, Long parentId) {
        return all.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .peek(c -> c.setChildren(buildTree(all, c.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public boolean addCategory(MaterialCategory category) {
        return save(category);
    }

    @Override
    public boolean updateCategory(MaterialCategory category) {
        return updateById(category);
    }

    @Override
    public boolean deleteCategory(Long id) {
        removeById(id);
        return true;
    }
}
