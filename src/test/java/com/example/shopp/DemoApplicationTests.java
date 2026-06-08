package com.example.shopp;

import com.example.shopp.entity.User;
import com.example.shopp.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 商品管理系统 - 单元测试类
 * 
 * 测试范围：
 * 1. Spring上下文加载测试
 * 2. 用户登录功能测试
 * 3. 用户注册重复校验测试
 * 4. 用户查询功能测试
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@SpringBootTest
class DemoApplicationTests {

    /** 注入UserMapper用于数据访问测试 */
    @Autowired
    private UserMapper userMapper;

    /**
     * 测试用例TC-001：Spring上下文加载测试
     * 验证Spring Boot应用能正常启动，所有Bean能正确注入
     */
    @Test
    void contextLoads() {
        // 如果Spring上下文加载失败，该测试会直接报错
        assertNotNull(userMapper, "UserMapper应该被成功注入");
        System.out.println("=== TC-001 通过：Spring上下文加载正常 ===");
    }

    /**
     * 测试用例TC-002：管理员登录功能测试
     * 使用预设的管理员账号验证登录
     */
    @Test
    void testAdminLogin() {
        // 使用初始数据中的管理员账号进行登录验证
        User user = userMapper.login("admin", "admin123");
        assertNotNull(user, "管理员登录应该成功");
        assertEquals("admin", user.getRole(), "角色应为admin");
        assertEquals("admin", user.getUsername(), "用户名应为admin");
        System.out.println("=== TC-002 通过：管理员登录功能正常 ===");
    }

    /**
     * 测试用例TC-003：普通用户登录功能测试
     */
    @Test
    void testUserLogin() {
        User user = userMapper.login("zhangsan", "123456");
        assertNotNull(user, "普通用户登录应该成功");
        assertEquals("user", user.getRole(), "角色应为user");
        System.out.println("=== TC-003 通过：普通用户登录功能正常 ===");
    }

    /**
     * 测试用例TC-004：错误密码登录测试
     * 验证使用错误密码时返回null
     */
    @Test
    void testLoginWithWrongPassword() {
        User user = userMapper.login("admin", "wrongpassword");
        assertNull(user, "错误密码应该返回null");
        System.out.println("=== TC-004 通过：错误密码拒绝登录 ===");
    }

    /**
     * 测试用例TC-005：用户名查重功能测试
     */
    @Test
    void testFindByUsername() {
        // 查询已存在的用户名
        User existing = userMapper.findByUsername("admin");
        assertNotNull(existing, "admin用户应该存在");

        // 查询不存在的用户名
        User notExist = userMapper.findByUsername("nonexistent_user_999");
        assertNull(notExist, "不存在的用户名应返回null");
        System.out.println("=== TC-005 通过：用户名查重功能正常 ===");
    }

    /**
     * 测试用例TC-006：用户总数统计测试
     */
    @Test
    void testCountUsers() {
        int count = userMapper.countAll();
        assertTrue(count >= 4, "应该至少有4个预设用户");
        System.out.println("=== TC-006 通过：用户总数统计正常，当前共 " + count + " 个用户 ===");
    }
}
