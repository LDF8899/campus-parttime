package com.campus.parttime.dto;

import lombok.Data;

/**
 * 通用审核 DTO（用于岗位审核、商家审核等）
 */
@Data
public class AuditDto {

    /** 目标id（岗位id 或 用户id） */
    private Long id;

    /** 审核结果: 2通过 3拒绝 */
    private Integer status;

    /** 审核备注 */
    private String remark;
}
