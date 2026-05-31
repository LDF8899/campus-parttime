package com.campus.parttime.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiCheckResponse {

    /** 企业状态: 存续 / 注销 / 吊销 */
    private String enterpriseStatus;

    /** 安全评分 0-100 */
    private Integer safetyScore;

    /** 风险等级: 低风险 / 中风险 / 高风险 */
    private String riskLevel;

    /** 风险说明 */
    private String riskDescription;

    /** 报名建议 */
    private String suggestion;
}
