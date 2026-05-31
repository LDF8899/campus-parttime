package com.campus.parttime.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.parttime.common.Result;
import com.campus.parttime.dto.AuditDto;
import com.campus.parttime.entity.User;
import com.campus.parttime.service.JobService;
import com.campus.parttime.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员控制器：用户管理、商家审核、岗位审核
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;

    /**
     * 权限校验辅助方法
     */
    private boolean isAdmin(String role) {
        return "admin".equals(role);
    }

    // ==================== 商家审核 ====================

    /**
     * 获取待审核商家列表
     * GET /api/admin/business/pending?page=1&size=10
     */
    @GetMapping("/business/pending")
    public Result<Page<User>> pendingBusinesses(
            @RequestAttribute String role,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!isAdmin(role)) return Result.error(403, "无权访问");
        return Result.success(userService.getPendingBusinesses(page, size));
    }

    /**
     * 审核商家
     * PUT /api/admin/business/approve
     */
    @PutMapping("/business/approve")
    public Result<?> approveBusiness(@RequestAttribute String role,
                                     @RequestBody AuditDto dto) {
        if (!isAdmin(role)) return Result.error(403, "无权访问");
        userService.approveBusiness(dto.getId(), dto.getStatus(), dto.getRemark());
        return Result.success("审核完成");
    }

    // ==================== 岗位审核 ====================

    /**
     * 获取待审核岗位列表
     * GET /api/admin/job/pending?page=1&size=10
     */
    @GetMapping("/job/pending")
    public Result<?> pendingJobs(
            @RequestAttribute String role,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!isAdmin(role)) return Result.error(403, "无权访问");
        return Result.success(jobService.getPendingJobs(page, size));
    }

    /**
     * 审核岗位
     * PUT /api/admin/job/audit
     */
    @PutMapping("/job/audit")
    public Result<?> auditJob(@RequestAttribute String role,
                              @RequestBody AuditDto dto) {
        if (!isAdmin(role)) return Result.error(403, "无权访问");
        jobService.auditJob(dto.getId(), dto.getStatus(), dto.getRemark());
        return Result.success("审核完成");
    }

    // ==================== 用户管理 ====================

    /**
     * 获取所有用户列表
     * GET /api/admin/user/list?page=1&size=10
     */
    @GetMapping("/user/list")
    public Result<Page<User>> userList(
            @RequestAttribute String role,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!isAdmin(role)) return Result.error(403, "无权访问");
        Page<User> result = userService.page(new Page<>(page, size));
        // 脱敏
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    /**
     * 禁用/启用用户
     * PUT /api/admin/user/toggle-status/{id}
     */
    @PutMapping("/user/toggle-status/{id}")
    public Result<?> toggleUserStatus(@RequestAttribute String role,
                                      @PathVariable Long id) {
        if (!isAdmin(role)) return Result.error(403, "无权访问");
        User user = userService.getById(id);
        if (user == null) return Result.error("用户不存在");
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userService.updateById(user);
        return Result.success(user.getStatus() == 1 ? "已启用" : "已禁用");
    }
}
