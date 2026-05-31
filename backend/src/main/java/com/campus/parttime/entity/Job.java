package com.campus.parttime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job")
public class Job {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布商家的用户id */
    private Long businessId;

    /** 岗位标题 */
    private String title;

    /** 岗位描述 */
    private String description;

    /** 薪资说明 */
    private String salary;

    /** 工作地点 */
    private String location;

    /** 纬度 */
    private Double latitude;

    /** 经度 */
    private Double longitude;

    /** 任职要求 */
    private String requirements;

    /** 状态: 1待审核 2已通过 3已拒绝 4已下架 */
    private Integer status;

    /** 审核备注 */
    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
