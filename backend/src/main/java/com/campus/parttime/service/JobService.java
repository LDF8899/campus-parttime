package com.campus.parttime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.parttime.dto.JobPublishDto;
import com.campus.parttime.entity.Job;
import com.campus.parttime.mapper.JobMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class JobService extends ServiceImpl<JobMapper, Job> {

    /**
     * 商家发布岗位
     */
    public Job publishJob(Long businessId, JobPublishDto dto) {
        Job job = new Job();
        job.setBusinessId(businessId);
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setSalary(dto.getSalary());
        job.setLocation(dto.getLocation());
        job.setLatitude(dto.getLatitude());
        job.setLongitude(dto.getLongitude());
        job.setRequirements(dto.getRequirements());
        job.setStatus(1); // 待审核
        save(job);
        log.info("商家 {} 发布岗位: {}", businessId, dto.getTitle());
        return job;
    }

    /**
     * 获取已审核通过的岗位列表（学生端）
     */
    public Page<Job> getApprovedJobs(int page, int size, String keyword) {
        LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<Job>()
                .eq(Job::getStatus, 2)
                .orderByDesc(Job::getCreateTime);

        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                    .like(Job::getTitle, keyword)
                    .or()
                    .like(Job::getDescription, keyword)
                    .or()
                    .like(Job::getLocation, keyword));
        }

        return page(new Page<>(page, size), wrapper);
    }

    /**
     * 获取商家自己发布的岗位
     */
    public Page<Job> getMyJobs(Long businessId, int page, int size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<Job>()
                        .eq(Job::getBusinessId, businessId)
                        .orderByDesc(Job::getCreateTime));
    }

    /**
     * 获取待审核岗位列表（管理员端）
     */
    public Page<Job> getPendingJobs(int page, int size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<Job>()
                        .eq(Job::getStatus, 1)
                        .orderByDesc(Job::getCreateTime));
    }

    /**
     * 审核岗位
     */
    public void auditJob(Long jobId, int status, String remark) {
        Job job = getById(jobId);
        if (job == null) {
            throw new RuntimeException("岗位不存在");
        }
        job.setStatus(status);
        job.setAuditRemark(remark);
        updateById(job);
        log.info("岗位审核: jobId={}, status={}", jobId, status);
    }

    /**
     * 商家下架岗位
     */
    public void offlineJob(Long jobId, Long businessId) {
        Job job = getById(jobId);
        if (job == null || !job.getBusinessId().equals(businessId)) {
            throw new RuntimeException("无权操作此岗位");
        }
        job.setStatus(4); // 已下架
        updateById(job);
    }
}
