package com.campus.parttime.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.parttime.common.Result;
import com.campus.parttime.entity.Application;
import com.campus.parttime.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 报名控制器：报名、审核、违约管理
 */
@RestController
@RequestMapping("/api/application")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    /**
     * 学生报名兼职
     * POST /api/application/apply?jobId=1
     */
    @PostMapping("/apply")
    public Result<?> apply(@RequestAttribute Long userId,
                           @RequestParam Long jobId) {
        applicationService.applyJob(userId, jobId);
        return Result.success("报名成功，等待商家确认");
    }

    /**
     * 学生查看自己的报名记录
     * GET /api/application/my?page=1&size=10
     */
    @GetMapping("/my")
    public Result<Page<Application>> myApplications(
            @RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(applicationService.getMyApplications(userId, page, size));
    }

    /**
     * 商家查看某岗位的报名列表
     * GET /api/application/job/{jobId}?page=1&size=10
     */
    @GetMapping("/job/{jobId}")
    public Result<Page<Application>> jobApplications(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(applicationService.getJobApplications(jobId, page, size));
    }

    /**
     * 商家确认录用
     * PUT /api/application/hire/{id}
     */
    @PutMapping("/hire/{id}")
    public Result<?> hire(@RequestAttribute Long userId,
                          @PathVariable Long id) {
        applicationService.confirmHire(id, userId);
        return Result.success("已确认录用");
    }

    /**
     * 商家拒绝报名
     * PUT /api/application/reject/{id}
     */
    @PutMapping("/reject/{id}")
    public Result<?> reject(@RequestAttribute Long userId,
                            @PathVariable Long id) {
        applicationService.rejectApplication(id, userId);
        return Result.success("已拒绝");
    }

    /**
     * 商家标记完成
     * PUT /api/application/complete/{id}
     */
    @PutMapping("/complete/{id}")
    public Result<?> complete(@RequestAttribute Long userId,
                              @PathVariable Long id) {
        applicationService.markComplete(id, userId);
        return Result.success("已标记为完成");
    }

    /**
     * 标记违约（商家或管理员）
     * PUT /api/application/break/{id}
     */
    @PutMapping("/break/{id}")
    public Result<?> markBreak(@RequestAttribute Long userId,
                               @PathVariable Long id) {
        applicationService.markBreak(id, userId);
        return Result.success("已标记违约");
    }

    /**
     * 学生查看自己的违约信息
     * GET /api/application/break-info
     */
    @GetMapping("/break-info")
    public Result<Map<String, Object>> breakInfo(@RequestAttribute Long userId) {
        return Result.success(applicationService.getBreakInfo(userId));
    }
}
