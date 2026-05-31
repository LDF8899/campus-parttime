package com.campus.parttime.controller;

import com.campus.parttime.common.Result;
import com.campus.parttime.entity.User;
import com.campus.parttime.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器：个人信息查看与修改
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户信息
     * GET /api/user/info
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestAttribute Long userId) {
        User user = userService.getById(userId);
        // 脱敏：不返回密码
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 修改个人信息
     * PUT /api/user/update
     */
    @PutMapping("/update")
    public Result<?> updateInfo(@RequestAttribute Long userId,
                                @RequestBody User updateData) {
        User user = userService.getById(userId);
        if (updateData.getRealName() != null) user.setRealName(updateData.getRealName());
        if (updateData.getPhone() != null) user.setPhone(updateData.getPhone());
        if (updateData.getEmail() != null) user.setEmail(updateData.getEmail());
        userService.updateById(user);
        return Result.success("修改成功");
    }
}
