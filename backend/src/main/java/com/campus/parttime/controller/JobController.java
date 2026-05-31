package com.campus.parttime.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.parttime.common.Result;
import com.campus.parttime.dto.JobPublishDto;
import com.campus.parttime.entity.Job;
import com.campus.parttime.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 岗位控制器：发布、查询、审核、下架
 */
@RestController
@RequestMapping("/api/job")
public class JobController {

    @Autowired
    private JobService jobService;

    /**
     * 岗位列表（公开，学生端浏览）
     * GET /api/job/list?page=1&size=10&keyword=xxx
     */
    @GetMapping("/list")
    public Result<Page<Job>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(jobService.getApprovedJobs(page, size, keyword));
    }

    /**
     * 岗位详情（公开）
     * GET /api/job/detail/{id}
     */
    @GetMapping("/detail/{id}")
    public Result<Job> detail(@PathVariable Long id) {
        Job job = jobService.getById(id);
        if (job == null) {
            return Result.error("岗位不存在");
        }
        return Result.success(job);
    }

    /**
     * 商家发布岗位
     * POST /api/job/publish
     */
    @PostMapping("/publish")
    public Result<Job> publish(@RequestAttribute Long userId,
                               @RequestAttribute String role,
                               @Valid @RequestBody JobPublishDto dto) {
        if (!"business".equals(role)) {
            return Result.error(403, "只有商家可以发布岗位");
        }
        Job job = jobService.publishJob(userId, dto);
        return Result.success("发布成功，等待管理员审核", job);
    }

    /**
     * 商家查看自己发布的岗位
     * GET /api/job/my?page=1&size=10
     */
    @GetMapping("/my")
    public Result<Page<Job>> myJobs(@RequestAttribute Long userId,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return Result.success(jobService.getMyJobs(userId, page, size));
    }

    /**
     * 商家下架岗位
     * PUT /api/job/offline/{id}
     */
    @PutMapping("/offline/{id}")
    public Result<?> offline(@RequestAttribute Long userId,
                             @PathVariable Long id) {
        jobService.offlineJob(id, userId);
        return Result.success("已下架");
    }
}
