package com.campus.parttime.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.parttime.dto.LoginDto;
import com.campus.parttime.dto.RegisterDto;
import com.campus.parttime.entity.User;
import com.campus.parttime.mapper.UserMapper;
import com.campus.parttime.util.JwtUtil;
import com.campus.parttime.util.PasswordEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    public void register(RegisterDto dto) {
        // 检查用户名是否已存在
        long count = lambdaQuery().eq(User::getUsername, dto.getUsername()).count();
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(1);

        // 商家注册默认待审核
        if ("business".equals(dto.getRole())) {
            user.setApproveStatus(1); // 待审核
        } else {
            user.setApproveStatus(2); // 学生直接通过
        }

        user.setBreakCount(0);
        save(user);
        log.info("用户注册成功: {}, 角色: {}", user.getUsername(), user.getRole());
    }

    /**
     * 用户登录
     */
    public Map<String, Object> login(LoginDto dto) {
        User user = lambdaQuery()
                .eq(User::getUsername, dto.getUsername())
                .one();

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("账户已被禁用，请联系管理员");
        }

        // 商家需要审核通过才能登录
        if ("business".equals(user.getRole()) && user.getApproveStatus() != 2) {
            String msg = switch (user.getApproveStatus()) {
                case 1 -> "商家资质待审核，请耐心等待";
                case 3 -> "商家资质审核未通过，请联系管理员";
                default -> "商家账户异常";
            };
            throw new RuntimeException(msg);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole());
        result.put("realName", user.getRealName());

        log.info("用户登录成功: {}", user.getUsername());
        return result;
    }

    /**
     * 获取待审核的商家列表
     */
    public Page<User> getPendingBusinesses(int page, int size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, "business")
                        .eq(User::getApproveStatus, 1)
                        .orderByDesc(User::getCreateTime));
    }

    /**
     * 审核商家
     */
    public void approveBusiness(Long userId, int status, String remark) {
        User user = getById(userId);
        if (user == null || !"business".equals(user.getRole())) {
            throw new RuntimeException("商家用户不存在");
        }
        user.setApproveStatus(status);
        updateById(user);
        log.info("商家审核: userId={}, status={}, remark={}", userId, status, remark);
    }
}
