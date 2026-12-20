package com.example.back.controller;

import com.exam.common.Result;
import com.exam.entity.ExamSubject;
import com.exam.service.ExamSubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subject")
public class SubjectController {

    @Autowired
    private ExamSubjectService subjectService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) Long categoryId) {
        if (categoryId != null) {
            return Result.success(subjectService.listByCategoryId(categoryId));
        }
        return Result.success(subjectService.list());
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody ExamSubject subject) {
        boolean success = subjectService.save(subject);
        if (success) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id,
                           @RequestBody ExamSubject subject) {
        subject.setId(id);
        boolean success = subjectService.updateById(subject);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        subjectService.removeById(id);
        return Result.success("删除成功");
    }
}
