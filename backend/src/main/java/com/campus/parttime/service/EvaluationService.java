package com.campus.parttime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.parttime.entity.Evaluation;
import com.campus.parttime.mapper.EvaluationMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvaluationService extends ServiceImpl<EvaluationMapper, Evaluation> {

    /**
     * 获取某岗位的所有评价
     */
    public List<Evaluation> getByJobId(Long jobId) {
        return list(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getJobId, jobId)
                .orderByDesc(Evaluation::getCreateTime));
    }

    /**
     * 获取某岗位的平均评分
     */
    public Double getAvgRating(Long jobId) {
        List<Evaluation> evaluations = getByJobId(jobId);
        if (evaluations.isEmpty()) return 0.0;
        return evaluations.stream()
                .mapToInt(Evaluation::getRating)
                .average()
                .orElse(0.0);
    }
}
