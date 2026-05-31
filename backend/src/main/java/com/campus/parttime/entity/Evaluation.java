package com.campus.parttime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("evaluation")
public class Evaluation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 岗位id */
    private Long jobId;

    /** 学生用户id */
    private Long studentId;

    /** 评分 1-5 */
    private Integer rating;

    /** 评价内容 */
    private String comment;

    private LocalDateTime createTime;
}
