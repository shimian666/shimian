package com.example.shopp.controller;

import com.example.shopp.entity.Product;
import com.example.shopp.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品管理控制器
 * 处理商品浏览、搜索和管理的HTTP请求
 * 
 * 路由前缀：/api/products
 * 
 * 权限控制：
 * - 普通用户可以浏览在售商品、搜索商品
 * - 管理员可以增删改查所有商品、上下架商品
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    /** 注入商品业务服务 */
    @Autowired
    private ProductService productService;

    /**
     * 获取所有在售商品列表（普通用户主页使用）
     * GET /api/products/list
     *
     * @return 在售商品列表
     */
    @GetMapping("/list")
    public List<Product> listOnSale() {
        return productService.getOnSaleProducts();
    }

    /**
     * 获取所有商品列表（管理员使用，含已下架商品）
     * GET /api/products/all
     * 
     * 权限：仅管理员
     *
     * @param session HTTP会话
     * @return 所有商品列表或错误信息
     */
    @GetMapping("/all")
    public Object getAllProducts(HttpSession session) {
        // 权限校验：检查是否为管理员
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return productService.getAllProducts();
    }

    /**
     * 获取商品详情
     * GET /api/products/detail?id=1
     *
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/detail")
    public Product getDetail(@RequestParam Integer id) {
        return productService.getById(id);
    }

    /**
     * 按分类筛选商品
     * GET /api/products/byCategory?categoryId=1
     *
     * @param categoryId 分类ID
     * @return 该分类下的在售商品列表
     */
    @GetMapping("/byCategory")
    public List<Product> getByCategory(@RequestParam Integer categoryId) {
        return productService.getByCategory(categoryId);
    }

    /**
     * 搜索商品
     * GET /api/products/search?keyword=手机
     * 
     * 在商品名称和描述中模糊搜索
     *
     * @param keyword 搜索关键词
     * @return 匹配的商品列表
     */
    @GetMapping("/search")
    public List<Product> search(@RequestParam String keyword) {
        return productService.search(keyword);
    }

    /**
     * 新增商品（管理员功能）
     * POST /api/products/add
     *
     * @param product 商品信息（JSON格式）
     * @param session HTTP会话
     * @return 操作结果
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Product product, HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return productService.add(product);
    }

    /**
     * 更新商品信息（管理员功能）
     * PUT /api/products/update
     *
     * @param product 包含更新数据的商品对象
     * @param session HTTP会话
     * @return 操作结果
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Product product, HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return productService.update(product);
    }

    /**
     * 切换商品上下架状态（管理员功能）
     * PUT /api/products/status?id=1&status=off_sale
     *
     * @param id     商品ID
     * @param status 新状态："on_sale"或"off_sale"
     * @param session HTTP会话
     * @return 操作结果
     */
    @PutMapping("/status")
    public Map<String, Object> updateStatus(
            @RequestParam Integer id,
            @RequestParam String status,
            HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return productService.updateStatus(id, status);
    }

    /**
     * 获取商品统计信息（管理员统计功能）
     * GET /api/products/statistics
     *
     * @param session HTTP会话
     * @return 统计数据或错误信息
     */
    @GetMapping("/statistics")
    public Object getStatistics(HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return productService.getStatistics();
    }

    // ========== 权限校验辅助方法 ==========

    /**
     * 判断当前用户是否为管理员
     * 从Session中获取用户信息并检查role字段
     *
     * @param session HTTP会话
     * @return true-管理员，false-非管理员或未登录
     */
    @SuppressWarnings("unchecked")
    private boolean isAdmin(HttpSession session) {
        Map<String, Object> user = (Map<String, Object>) session.getAttribute("user");
        return user != null && "admin".equals(user.get("role"));
    }

    /**
     * 返回管理员权限不足的响应
     *
     * @return 包含错误信息的Map
     */
    private Map<String, Object> adminOnlyResponse() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "权限不足！仅管理员可执行此操作。");
        return result;
    }
}
