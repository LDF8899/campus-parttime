package com.campus.parttime.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterDto {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /** student / business */
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(student|business)$", message = "角色只能是 student 或 business")
    private String role;

    private String realName;

    private String phone;

    private String email;
}
