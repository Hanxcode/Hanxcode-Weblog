package com.quanxiaoha.weblog.admin.config;

import com.quanxiaoha.weblog.common.domain.dos.UserDO;
import com.quanxiaoha.weblog.common.domain.dos.UserRoleDO;
import com.quanxiaoha.weblog.common.domain.mapper.UserMapper;
import com.quanxiaoha.weblog.common.domain.mapper.UserRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 启动初始化：保证默认管理员账号存在并使用 BCrypt 加密的密码
 */
@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String username = "admin";
        String rawPassword = "123456";

        UserDO user = userMapper.findByUsername(username);
        String encoded = passwordEncoder.encode(rawPassword);

        if (Objects.isNull(user)) {
            log.info("[init] 创建默认管理员账号: {}", username);
            UserDO newUser = UserDO.builder()
                    .username(username)
                    .password(encoded)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            userMapper.insert(newUser);
        } else {
            // 总是把管理员密码重置为 rawPassword 的 BCrypt 值（开发环境保证能登录）
            log.info("[init] 同步管理员密码为最新的 BCrypt 加密值");
            com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserDO> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<>();
            wrapper.set(UserDO::getPassword, encoded);
            wrapper.set(UserDO::getUpdateTime, LocalDateTime.now());
            wrapper.eq(UserDO::getUsername, username);
            userMapper.update(null, wrapper);
        }

        // 写入管理员角色
        try {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserRoleDO> dup =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            dup.eq(UserRoleDO::getUsername, username);
            Long cnt = userRoleMapper.selectCount(dup);
            if (cnt == null || cnt == 0) {
                UserRoleDO role = UserRoleDO.builder()
                        .username(username)
                        .role("ROLE_ADMIN")
                        .createTime(new java.util.Date())
                        .build();
                userRoleMapper.insert(role);
            }
        } catch (Exception ignore) {
            // 已存在
        }
    }
}
