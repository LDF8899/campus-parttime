package com.campus.parttime.controller;

import com.campus.parttime.common.Result;
import com.campus.parttime.entity.*;
import com.campus.parttime.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计控制器：个人中心 + 管理仪表盘
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired private UserService userService;
    @Autowired private JobService jobService;
    @Autowired private ApplicationService applicationService;
    @Autowired private EvaluationService evaluationService;

    // ==================== 学生个人中心 ====================

    /**
     * 学生统计面板
     * GET /api/stats/student
     */
    @GetMapping("/student")
    public Result<Map<String, Object>> studentStats(@RequestAttribute Long userId) {
        Map<String, Object> data = new HashMap<>();

        // 基本信息
        User user = userService.getById(userId);
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("breakCount", user.getBreakCount());
        data.put("blacklistEndTime", user.getBlacklistEndTime());
        data.put("isBlacklisted",
                user.getBlacklistEndTime() != null && user.getBlacklistEndTime().isAfter(LocalDateTime.now()));

        // 报名统计
        long totalApps = applicationService.lambdaQuery().eq(Application::getStudentId, userId).count();
        long pendingApps = applicationService.lambdaQuery().eq(Application::getStudentId, userId).eq(Application::getStatus, 1).count();
        long hiredApps = applicationService.lambdaQuery().eq(Application::getStudentId, userId).eq(Application::getStatus, 2).count();
        long completedApps = applicationService.lambdaQuery().eq(Application::getStudentId, userId).eq(Application::getStatus, 4).count();
        long rejectedApps = applicationService.lambdaQuery().eq(Application::getStudentId, userId).eq(Application::getStatus, 3).count();
        long breakApps = applicationService.lambdaQuery().eq(Application::getStudentId, userId).eq(Application::getStatus, 5).count();

        data.put("stats", Map.of(
                "total", totalApps,
                "pending", pendingApps,
                "hired", hiredApps,
                "completed", completedApps,
                "rejected", rejectedApps,
                "break", breakApps
        ));

        // 最近报名
        List<Application> recentApps = applicationService.lambdaQuery()
                .eq(Application::getStudentId, userId)
                .orderByDesc(Application::getApplyTime)
                .last("LIMIT 5")
                .list();
        data.put("recentApplications", recentApps);

        return Result.success(data);
    }

    // ==================== 商家个人中心 ====================

    /**
     * 商家统计面板
     * GET /api/stats/business
     */
    @GetMapping("/business")
    public Result<Map<String, Object>> businessStats(@RequestAttribute Long userId) {
        Map<String, Object> data = new HashMap<>();

        // 基本信息
        User user = userService.getById(userId);
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("approveStatus", user.getApproveStatus());

        // 岗位统计
        long totalJobs = jobService.lambdaQuery().eq(Job::getBusinessId, userId).count();
        long approvedJobs = jobService.lambdaQuery().eq(Job::getBusinessId, userId).eq(Job::getStatus, 2).count();
        long pendingJobs = jobService.lambdaQuery().eq(Job::getBusinessId, userId).eq(Job::getStatus, 1).count();
        long rejectedJobs = jobService.lambdaQuery().eq(Job::getBusinessId, userId).eq(Job::getStatus, 3).count();
        long offlineJobs = jobService.lambdaQuery().eq(Job::getBusinessId, userId).eq(Job::getStatus, 4).count();

        data.put("jobStats", Map.of(
                "total", totalJobs,
                "approved", approvedJobs,
                "pending", pendingJobs,
                "rejected", rejectedJobs,
                "offline", offlineJobs
        ));

        // 获取商家所有岗位id
        List<Job> myJobs = jobService.lambdaQuery().eq(Job::getBusinessId, userId).select(Job::getId).list();
        List<Long> jobIds = myJobs.stream().map(Job::getId).collect(Collectors.toList());

        // 报名统计（所有岗位的报名）
        long totalApps = jobIds.isEmpty() ? 0 :
                applicationService.lambdaQuery().in(Application::getJobId, jobIds).count();
        long pendingApps = jobIds.isEmpty() ? 0 :
                applicationService.lambdaQuery().in(Application::getJobId, jobIds).eq(Application::getStatus, 1).count();
        long hiredApps = jobIds.isEmpty() ? 0 :
                applicationService.lambdaQuery().in(Application::getJobId, jobIds).eq(Application::getStatus, 2).count();
        long completedApps = jobIds.isEmpty() ? 0 :
                applicationService.lambdaQuery().in(Application::getJobId, jobIds).eq(Application::getStatus, 4).count();

        data.put("appStats", Map.of(
                "total", totalApps,
                "pending", pendingApps,
                "hired", hiredApps,
                "completed", completedApps
        ));

        // 最近岗位
        List<Job> recentJobs = jobService.lambdaQuery()
                .eq(Job::getBusinessId, userId)
                .orderByDesc(Job::getCreateTime)
                .last("LIMIT 5")
                .list();
        data.put("recentJobs", recentJobs);

        return Result.success(data);
    }

    // ==================== 管理员仪表盘 ====================

    /**
     * 管理员数据仪表盘
     * GET /api/stats/admin
     */
    @GetMapping("/admin")
    public Result<Map<String, Object>> adminStats(@RequestAttribute String role) {
        if (!"admin".equals(role)) {
            return Result.error(403, "无权访问");
        }

        Map<String, Object> data = new HashMap<>();

        // 用户统计
        long totalUsers = userService.count();
        long studentCount = userService.lambdaQuery().eq(User::getRole, "student").count();
        long businessCount = userService.lambdaQuery().eq(User::getRole, "business").count();
        long pendingBusiness = userService.lambdaQuery().eq(User::getRole, "business").eq(User::getApproveStatus, 1).count();
        long disabledUsers = userService.lambdaQuery().eq(User::getStatus, 0).count();
        long blacklistedUsers = userService.lambdaQuery()
                .isNotNull(User::getBlacklistEndTime)
                .ge(User::getBlacklistEndTime, LocalDateTime.now())
                .count();

        data.put("userStats", Map.of(
                "total", totalUsers,
                "students", studentCount,
                "businesses", businessCount,
                "pendingBusiness", pendingBusiness,
                "disabled", disabledUsers,
                "blacklisted", blacklistedUsers
        ));

        // 岗位统计
        long totalJobs = jobService.count();
        long approvedJobs = jobService.lambdaQuery().eq(Job::getStatus, 2).count();
        long pendingJobs = jobService.lambdaQuery().eq(Job::getStatus, 1).count();
        long rejectedJobs = jobService.lambdaQuery().eq(Job::getStatus, 3).count();

        data.put("jobStats", Map.of(
                "total", totalJobs,
                "approved", approvedJobs,
                "pending", pendingJobs,
                "rejected", rejectedJobs
        ));

        // 报名统计
        long totalApps = applicationService.count();
        long pendingApps = applicationService.lambdaQuery().eq(Application::getStatus, 1).count();
        long hiredApps = applicationService.lambdaQuery().eq(Application::getStatus, 2).count();
        long completedApps = applicationService.lambdaQuery().eq(Application::getStatus, 4).count();
        long breakApps = applicationService.lambdaQuery().eq(Application::getStatus, 5).count();

        data.put("appStats", Map.of(
                "total", totalApps,
                "pending", pendingApps,
                "hired", hiredApps,
                "completed", completedApps,
                "break", breakApps
        ));

        // 评价统计
        long totalEvals = evaluationService.count();

        data.put("evalStats", Map.of(
                "total", totalEvals
        ));

        // 今日新增
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        long todayUsers = userService.lambdaQuery().ge(User::getCreateTime, todayStart).count();
        long todayJobs = jobService.lambdaQuery().ge(Job::getCreateTime, todayStart).count();
        long todayApps = applicationService.lambdaQuery().ge(Application::getApplyTime, todayStart).count();

        data.put("todayStats", Map.of(
                "newUsers", todayUsers,
                "newJobs", todayJobs,
                "newApps", todayApps
        ));

        // 最近注册用户
        List<User> recentUsers = userService.lambdaQuery()
                .orderByDesc(User::getCreateTime)
                .last("LIMIT 5")
                .list();
        recentUsers.forEach(u -> u.setPassword(null));
        data.put("recentUsers", recentUsers);

        // 最近岗位
        List<Job> recentJobs = jobService.lambdaQuery()
                .orderByDesc(Job::getCreateTime)
                .last("LIMIT 5")
                .list();
        data.put("recentJobs", recentJobs);

        return Result.success(data);
    }
}
