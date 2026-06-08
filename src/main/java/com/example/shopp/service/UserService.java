package com.example.shopp.service;

import com.example.shopp.entity.User;
import com.example.shopp.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户业务逻辑服务类
 * 
 * 负责处理用户相关的核心业务：
 * 1. 用户登录验证
 * 2. 用户注册（含用户名重复校验）
 * 3. 用户信息查询
 * 4. 用户列表查询（管理员功能）
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Service
public class UserService {

    /** 注入UserMapper数据访问对象 */
    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录
     * 验证用户名和密码，返回登录结果
     *
     * @param username 登录用户名
     * @param password 登录密码
     * @return 包含success、message和userData的结果Map
     *         success=true表示登录成功，false表示失败
     */
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();
        
        // 参数校验：用户名和密码不能为空
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "用户名和密码不能为空！");
            return result;
        }
        
        // 调用Mapper进行数据库验证
        User user = userMapper.login(username.trim(), password.trim());
        
        if (user != null) {
            // 登录成功：返回用户信息（但不返回密码）
            result.put("success", true);
            result.put("message", "登录成功！");
            // 构建安全的用户数据（移除密码字段）
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("role", user.getRole());
            userData.put("realName", user.getRealName());
            userData.put("phone", user.getPhone());
            result.put("data", userData);
        } else {
            // 登录失败：用户名或密码错误
            result.put("success", false);
            result.put("message", "用户名或密码错误！");
        }
        
        return result;
    }

    /**
     * 用户注册
     * 检查用户名是否已存在，然后创建新用户
     *
     * @param user 包含注册信息的用户对象
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> register(User user) {
        Map<String, Object> result = new HashMap<>();
        
        // 参数校验
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "用户名不能为空！");
            return result;
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "密码不能为空！");
            return result;
        }
        if (user.getPassword().length() < 6) {
            result.put("success", false);
            result.put("message", "密码长度不能少于6位！");
            return result;
        }
        
        // 检查用户名是否已被注册
        User existingUser = userMapper.findByUsername(user.getUsername().trim());
        if (existingUser != null) {
            result.put("success", false);
            result.put("message", "该用户名已被注册，请换一个！");
            return result;
        }
        
        // 设置默认角色为普通用户
        user.setRole("user");
        
        // 执行注册插入
        int rows = userMapper.insert(user);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "注册成功！请登录。");
        } else {
            result.put("success", false);
            result.put("message", "注册失败，请稍后重试！");
        }
        
        return result;
    }

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户对象
     */
    public User findById(Integer id) {
        return userMapper.findById(id);
    }

    /**
     * 查询所有用户列表（管理员功能）
     *
     * @return 所有用户的列表
     */
    public List<User> findAllUsers() {
        return userMapper.findAllUsers();
    }

    /**
     * 获取用户总数（管理员统计功能）
     *
     * @return 用户总数量
     */
    public int countAll() {
        return userMapper.countAll();
    }
}
