package com.example.shopp.controller;

import com.example.shopp.entity.User;
import com.example.shopp.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 登录注册控制器
 * 处理用户登录、注册、注销及获取当前用户信息等请求
 * 
 * 路由前缀：/api
 * 
 * Session说明：
 * - 登录成功后将用户信息存入HttpSession
 * - 后续请求通过Session判断用户身份和权限
 * - Session中的user对象包含id、username、role等关键字段
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api")
public class LoginController {

    /** 注入用户业务服务 */
    @Autowired
    private UserService userService;

    /**
     * 用户登录接口
     * POST /api/login
     * 
     * 请求参数：
     *   username - 用户名
     *   password - 密码
     * 
     * 登录成功后将用户信息存入Session
     *
     * @param username 用户名
     * @param password 密码
     * @param session  HTTP会话对象
     * @return 登录结果（含用户角色信息）
     */
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session) {
        
        // 调用业务层进行登录验证
        Map<String, Object> result = userService.login(username, password);
        
        // 登录成功则将会话信息存入Session
        if ((boolean) result.get("success")) {
            session.setAttribute("user", result.get("data"));
        }
        
        return result;
    }

    /**
     * 用户注册接口
     * POST /api/register
     * 
     * 请求参数：
     *   username  - 用户名（必填，唯一）
     *   password  - 密码（必填，至少6位）
     *   realName  - 真实姓名（可选）
     *   phone     - 联系电话（可选）
     *
     * @param user 包含注册信息的用户对象
     * @return 注册结果
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        return userService.register(user);
    }

    /**
     * 获取当前登录用户信息
     * GET /api/currentUser
     * 
     * 前端每次刷新页面时调用此接口恢复用户状态
     *
     * @param session HTTP会话对象
     * @return 当前登录用户信息，未登录则返回null
     */
    @GetMapping("/currentUser")
    public Object getCurrentUser(HttpSession session) {
        // 从Session中获取已登录的用户信息
        return session.getAttribute("user");
    }

    /**
     * 用户注销接口
     * POST /api/logout
     * 
     * 清除Session中的用户信息
     *
     * @param session HTTP会话对象
     * @return 注销结果
     */
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        // 清除Session，即使用户注销
        session.invalidate();
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("message", "已安全退出！");
        return result;
    }
}
