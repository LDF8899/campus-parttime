package com.campus.parttime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.parttime.entity.Application;
import com.campus.parttime.entity.Job;
import com.campus.parttime.entity.User;
import com.campus.parttime.mapper.ApplicationMapper;
import com.campus.parttime.mapper.JobMapper;
import com.campus.parttime.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class ApplicationService extends ServiceImpl<ApplicationMapper, Application> {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JobMapper jobMapper;

    /**
     * 学生报名兼职
     */
    @Transactional
    public void applyJob(Long studentId, Long jobId) {
        User student = userMapper.selectById(studentId);

        // 1. 检查是否被拉黑
        if (student.getBlacklistEndTime() != null
                && student.getBlacklistEndTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("您因违约已被拉黑至 "
                    + student.getBlacklistEndTime().toLocalDate()
                    + "，期间无法报名");
        }

        // 2. 检查岗位状态
        Job job = jobMapper.selectById(jobId);
        if (job == null || job.getStatus() != 2) {
            throw new RuntimeException("岗位不存在或未审核通过");
        }

        // 3. 检查是否重复报名
        long count = lambdaQuery()
                .eq(Application::getStudentId, studentId)
                .eq(Application::getJobId, jobId)
                .in(Application::getStatus, 1, 2) // 待确认或已录用
                .count();
        if (count > 0) {
            throw new RuntimeException("您已报名该岗位，请勿重复报名");
        }

        // 4. 创建报名记录
        Application app = new Application();
        app.setJobId(jobId);
        app.setStudentId(studentId);
        app.setStatus(1); // 待确认
        save(app);
        log.info("学生 {} 报名岗位 {}", studentId, jobId);
    }

    /**
     * 商家/管理员标记学生违约
     * 违约3次自动拉黑1个月
     */
    @Transactional
    public void markBreak(Long applicationId, Long operatorId) {
        Application app = getById(applicationId);
        if (app == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (app.getStatus() == 5) {
            throw new RuntimeException("该记录已标记为违约");
        }

        app.setStatus(5); // 违约
        updateById(app);

        // 增加学生违约次数
        User student = userMapper.selectById(app.getStudentId());
        student.setBreakCount(student.getBreakCount() + 1);

        // 违约3次拉黑1个月
        if (student.getBreakCount() >= 3) {
            student.setBlacklistEndTime(LocalDateTime.now().plusMonths(1));
            log.warn("学生 {} 违约{}次，拉黑至 {}", student.getId(),
                    student.getBreakCount(), student.getBlacklistEndTime());
        }

        userMapper.updateById(student);
        log.info("标记违约: applicationId={}, studentId={}, 违约次数={}",
                applicationId, student.getId(), student.getBreakCount());
    }

    /**
     * 商家确认录用学生
     */
    @Transactional
    public void confirmHire(Long applicationId, Long businessId) {
        Application app = getById(applicationId);
        if (app == null) throw new RuntimeException("报名记录不存在");

        // 验证岗位归属
        Job job = jobMapper.selectById(app.getJobId());
        if (job == null || !job.getBusinessId().equals(businessId)) {
            throw new RuntimeException("无权操作此报名记录");
        }

        app.setStatus(2); // 已录用
        updateById(app);
    }

    /**
     * 商家拒绝学生
     */
    @Transactional
    public void rejectApplication(Long applicationId, Long businessId) {
        Application app = getById(applicationId);
        if (app == null) throw new RuntimeException("报名记录不存在");

        Job job = jobMapper.selectById(app.getJobId());
        if (job == null || !job.getBusinessId().equals(businessId)) {
            throw new RuntimeException("无权操作此报名记录");
        }

        app.setStatus(3); // 已拒绝
        updateById(app);
    }

    /**
     * 商家标记完成
     */
    @Transactional
    public void markComplete(Long applicationId, Long businessId) {
        Application app = getById(applicationId);
        if (app == null) throw new RuntimeException("报名记录不存在");

        Job job = jobMapper.selectById(app.getJobId());
        if (job == null || !job.getBusinessId().equals(businessId)) {
            throw new RuntimeException("无权操作此报名记录");
        }

        app.setStatus(4); // 已完成
        updateById(app);
    }

    /**
     * 学生查看自己的报名记录
     */
    public Page<Application> getMyApplications(Long studentId, int page, int size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStudentId, studentId)
                        .orderByDesc(Application::getApplyTime));
    }

    /**
     * 商家查看某岗位的报名列表
     */
    public Page<Application> getJobApplications(Long jobId, int page, int size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getJobId, jobId)
                        .orderByDesc(Application::getApplyTime));
    }

    /**
     * 查询学生违约信息
     */
    public Map<String, Object> getBreakInfo(Long studentId) {
        User student = userMapper.selectById(studentId);
        Map<String, Object> map = new HashMap<>();
        map.put("breakCount", student.getBreakCount());
        map.put("blacklistEndTime", student.getBlacklistEndTime());
        map.put("isBlacklisted",
                student.getBlacklistEndTime() != null
                        && student.getBlacklistEndTime().isAfter(LocalDateTime.now()));
        return map;
    }
}
