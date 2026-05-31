package com.campus.parttime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_audit_log")
public class AiAuditLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String companyName;

    private String creditCode;

    private String jobDesc;

    /** AI 返回的原始 JSON 结果 */
    private String resultJson;

    private LocalDateTime createTime;
}
