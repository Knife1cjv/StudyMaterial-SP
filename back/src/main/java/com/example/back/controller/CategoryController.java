package com.example.back.controller;

import com.exam.common.Result;
import com.exam.entity.MaterialCategory;
import com.exam.service.MaterialCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private MaterialCategoryService categoryService;

    @GetMapping("/tree")
    public Result<?> tree() {
        List<MaterialCategory> tree = categoryService.getTreeList();
        return Result.success(tree);
    }

    @GetMapping("/list")
    public Result<?> list() {
        return Result.success(categoryService.list());
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody MaterialCategory category) {
        boolean success = categoryService.addCategory(category);
        if (success) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id,
                           @RequestBody MaterialCategory category) {
        category.setId(id);
        boolean success = categoryService.updateCategory(category);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功");
    }
}
