package com.quanxiaoha.weblog.web;

import com.quanxiaoha.weblog.common.domain.dos.UserDO;
import com.quanxiaoha.weblog.common.domain.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Date;

@SpringBootTest
@Slf4j
class WeblogWebApplicationTests {

    @Autowired
    private UserMapper userMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void testLog() {
        log.info("这是一行 Info 级别日志");
        log.warn("这是一行 Warn 级别日志");
        log.error("这是一行 Error 级别日志");

        // 占位符
        String author = "犬小哈";
        log.info("这是一行带有占位符日志，作者：{}", author);
    }

    @Test
    void insertTest() {
        // 1. 实例化 PasswordEncoder 的主流实现类 BCryptPasswordEncoder
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        // 2. 设定你的明文密码（比如你想把密码设为 admin）
        String rawPassword = "test";

        // 3. 调用接口定义的 encode 方法进行加密
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // 4. 打印输出加密后的密文
        System.out.println("--- 密码生成器 ---");
        System.out.println("明文密码: " + rawPassword);
        System.out.println("加密密文: " + encodedPassword);

        // 5. 测试接口定义的 matches 方法（这也是你登录时后端会自动执行的校验逻辑）
        boolean isMatch = passwordEncoder.matches(rawPassword, encodedPassword);
        System.out.println("比对验证: " + (isMatch ? "匹配成功！" : "匹配失败！"));

    }

}
