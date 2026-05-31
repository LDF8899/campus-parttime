package com.campus.parttime.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号 */
    private String username;

    /** BCrypt 加密密码 */
    private String password;

    /** 角色: student / business / admin */
    private String role;

    /** 真实姓名 */
    private String realName;

    private String phone;

    private String email;

    /** 1启用 0禁用 */
    private Integer status;

    /** 商家审核状态: 1待审核 2通过 3拒绝 */
    private Integer approveStatus;

    /** 违约次数 */
    private Integer breakCount;

    /** 拉黑截止时间 */
    private LocalDateTime blacklistEndTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
