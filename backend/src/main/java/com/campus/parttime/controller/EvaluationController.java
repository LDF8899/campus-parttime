package com.campus.parttime.controller;

import com.campus.parttime.common.Result;
import com.campus.parttime.entity.Evaluation;
import com.campus.parttime.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    /**
     * 学生添加评价
     * POST /api/evaluation/add
     */
    @PostMapping("/add")
    public Result<?> addEvaluation(@RequestAttribute Long userId,
                                   @RequestBody Evaluation evaluation) {
        evaluation.setStudentId(userId);
        evaluationService.save(evaluation);
        return Result.success("评价成功");
    }

    /**
     * 查看某岗位的评价列表（公开）
     * GET /api/evaluation/job/{jobId}
     */
    @GetMapping("/job/{jobId}")
    public Result<List<Evaluation>> getByJob(@PathVariable Long jobId) {
        return Result.success(evaluationService.getByJobId(jobId));
    }

    /**
     * 查看某岗位的平均评分
     * GET /api/evaluation/job/{jobId}/avg
     */
    @GetMapping("/job/{jobId}/avg")
    public Result<Double> getAvgRating(@PathVariable Long jobId) {
        return Result.success(evaluationService.getAvgRating(jobId));
    }
}
