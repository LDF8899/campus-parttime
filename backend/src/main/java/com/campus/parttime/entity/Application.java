package com.campus.parttime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("application")
public class Application {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 岗位id */
    private Long jobId;

    /** 学生用户id */
    private Long studentId;

    /** 申请时间 */
    private LocalDateTime applyTime;

    /** 状态: 1待确认 2已录用 3已拒绝 4已完成 5违约 */
    private Integer status;

    /** 备注 */
    private String remark;
}
