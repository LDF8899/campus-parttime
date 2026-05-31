package com.campus.parttime.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.parttime.dto.AiCheckRequest;
import com.campus.parttime.dto.AiCheckResponse;
import com.campus.parttime.entity.AiAuditLog;
import com.campus.parttime.mapper.AiAuditLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * AI 企业安全核查服务
 * 当前为模拟实现，可替换为真实 API（天眼查/企查查/阿里云风险识别等）
 */
@Slf4j
@Service
public class AiSecurityService extends ServiceImpl<AiAuditLogMapper, AiAuditLog> {

    /**
     * 执行企业安全核查
     */
    public AiCheckResponse checkCompany(AiCheckRequest request) {
        String desc = (request.getJobDescription() != null)
                ? request.getJobDescription().toLowerCase()
                : "";

        // ========== 1. 关键词风险检测 ==========
        boolean hasRiskWord = desc.contains("押金")
                || desc.contains("刷单")
                || desc.contains("先交费")
                || desc.contains("保证金")
                || desc.contains("传销")
                || desc.contains("贷款");

        boolean highSalarySuspect = desc.contains("日薪1000")
                || desc.contains("月入过万")
                || desc.contains("轻松日赚")
                || desc.contains("零门槛高薪");

        // ========== 2. 模拟企业数据（真实场景替换为 HTTP 调用） ==========
        String enterpriseStatus = "存续";
        int safetyScore = 85;
        String riskLevel = "低风险";
        String riskDesc = "";
        String suggestion = "该企业资质正常，岗位信息无明显风险，可放心报名。";

        // ========== 3. 风险评估逻辑 ==========
        if (hasRiskWord || highSalarySuspect) {
            safetyScore = hasRiskWord ? 25 : 45;
            riskLevel = "高风险";
            StringBuilder sb = new StringBuilder();
            if (hasRiskWord) sb.append("岗位描述包含敏感词（押金/刷单/先交费等），疑似诈骗。");
            if (highSalarySuspect) sb.append("薪资描述异常偏高，存在诱导嫌疑。");
            riskDesc = sb.toString();
            suggestion = "强烈不建议报名，谨防上当受骗。如已缴费请及时报警。";
        } else {
            // 模拟基于信用代码的失信检测
            String creditCode = request.getCreditCode();
            if (creditCode != null && creditCode.startsWith("911")) {
                safetyScore = 30;
                riskLevel = "高风险";
                riskDesc = "该企业存在失信记录或经营异常，请谨慎对待。";
                suggestion = "存在重大风险，请勿报名。";
            } else if (creditCode != null && creditCode.startsWith("913")) {
                safetyScore = 60;
                riskLevel = "中风险";
                riskDesc = "该企业注册时间较短，建议进一步了解。";
                suggestion = "建议先了解企业背景，谨慎报名。";
            }
        }

        AiCheckResponse response = AiCheckResponse.builder()
                .enterpriseStatus(enterpriseStatus)
                .safetyScore(safetyScore)
                .riskLevel(riskLevel)
                .riskDescription(riskDesc)
                .suggestion(suggestion)
                .build();

        // ========== 4. 保存核查日志 ==========
        AiAuditLog logEntity = new AiAuditLog();
        logEntity.setCompanyName(request.getCompanyName());
        logEntity.setCreditCode(request.getCreditCode());
        logEntity.setJobDesc(request.getJobDescription());
        logEntity.setResultJson(JSON.toJSONString(response));
        save(logEntity);

        log.info("AI核查完成: company={}, score={}, risk={}",
                request.getCompanyName(), safetyScore, riskLevel);

        return response;
    }
}
