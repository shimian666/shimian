package com.example.shopp.controller;

import com.example.shopp.entity.Category;
import com.example.shopp.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品分类管理控制器
 * 处理分类的查询和管理请求
 * 
 * 路由前缀：/api/categories
 * 
 * 权限控制：
 * - 普通用户可以查看分类列表（用于商品筛选）
 * - 管理员可以新增、修改、删除分类
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    /** 注入分类业务服务 */
    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类列表
     * GET /api/categories/list
     * 
     * 所有用户均可访问，用于商品筛选导航
     *
     * @return 所有分类的列表
     */
    @GetMapping("/list")
    public List<Category> list() {
        return categoryService.findAll();
    }

    /**
     * 获取分类详情
     * GET /api/categories/detail?id=1
     *
     * @param id 分类ID
     * @return 分类详情
     */
    @GetMapping("/detail")
    public Category detail(@RequestParam Integer id) {
        return categoryService.findById(id);
    }

    /**
     * 新增分类（管理员功能）
     * POST /api/categories/add
     *
     * @param category 分类信息（JSON格式，包含name和description）
     * @param session  HTTP会话
     * @return 操作结果
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Category category, HttpSession session) {
        // 管理员权限校验
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return categoryService.add(category);
    }

    /**
     * 更新分类信息（管理员功能）
     * PUT /api/categories/update
     *
     * @param category 包含更新数据的分类对象
     * @param session  HTTP会话
     * @return 操作结果
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Category category, HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return categoryService.update(category);
    }

    /**
     * 删除分类（管理员功能）
     * DELETE /api/categories/delete?id=1
     * 
     * 注意：删除分类前会检查该分类下是否还有商品
     * 如果有商品则拒绝删除并提示
     *
     * @param id      分类ID
     * @param session HTTP会话
     * @return 操作结果
     */
    @DeleteMapping("/delete")
    public Map<String, Object> delete(@RequestParam Integer id, HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return categoryService.delete(id);
    }

    // ========== 权限校验辅助方法 ==========

    /**
     * 判断当前用户是否为管理员
     */
    @SuppressWarnings("unchecked")
    private boolean isAdmin(HttpSession session) {
        Map<String, Object> user = (Map<String, Object>) session.getAttribute("user");
        return user != null && "admin".equals(user.get("role"));
    }

    /**
     * 返回权限拒绝响应
     */
    private Map<String, Object> adminOnlyResponse() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "权限不足！仅管理员可执行此操作。");
        return result;
    }
}
