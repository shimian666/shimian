package com.example.shopp.controller;

import com.example.shopp.entity.Order;
import com.example.shopp.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单管理控制器
 * 处理订单创建、查询和管理的HTTP请求
 * 
 * 路由前缀：/api/orders
 * 
 * 权限控制：
 * - 普通用户可以创建订单、查询自己的订单、取消待处理订单
 * - 管理员可以查看所有订单、更新订单状态、查看销售统计
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    /** 注入订单业务服务 */
    @Autowired
    private OrderService orderService;

    /**
     * 创建订单（用户下单）
     * POST /api/orders/create
     * 
     * 请求参数：
     *   productId - 商品ID
     *   quantity  - 购买数量
     * 
     * 流程：
     * 1. 校验商品是否存在且在售
     * 2. 检查库存是否充足
     * 3. 扣减库存
     * 4. 创建订单记录
     * 以上操作在同一事务中，保证数据一致性
     *
     * @param productId 商品ID
     * @param quantity  购买数量
     * @param session   HTTP会话（获取当前用户ID）
     * @return 订单元数据
     */
    @PostMapping("/create")
    public Map<String, Object> create(
            @RequestParam Integer productId,
            @RequestParam Integer quantity,
            HttpSession session) {
        
        // 获取当前登录用户ID
        Integer userId = getCurrentUserId(session);
        if (userId == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录！");
            return result;
        }
        
        return orderService.createOrder(userId, productId, quantity);
    }

    /**
     * 查询当前用户的订单列表
     * GET /api/orders/my
     *
     * @param session HTTP会话
     * @return 当前用户的订单列表或错误信息
     */
    @GetMapping("/my")
    public Object getMyOrders(HttpSession session) {
        Integer userId = getCurrentUserId(session);
        if (userId == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录！");
            return result;
        }
        return orderService.getUserOrders(userId);
    }

    /**
     * 查询所有订单列表（管理员功能）
     * GET /api/orders/all
     *
     * @param session HTTP会话
     * @return 所有订单列表或错误信息
     */
    @GetMapping("/all")
    public Object getAllOrders(HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return orderService.getAllOrders();
    }

    /**
     * 用户取消订单
     * POST /api/orders/cancel
     * 
     * 只有"pending"（待处理）状态的订单可以取消
     * 会验证订单是否属于当前用户
     *
     * @param orderId 订单ID
     * @param session HTTP会话
     * @return 操作结果
     */
    @PostMapping("/cancel")
    public Map<String, Object> cancel(@RequestParam Integer orderId, HttpSession session) {
        Integer userId = getCurrentUserId(session);
        if (userId == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录！");
            return result;
        }
        return orderService.cancelOrder(orderId, userId);
    }

    /**
     * 管理员更新订单状态（发货、完成等）
     * PUT /api/orders/status?orderId=1&status=shipped
     * 
     * 支持的状态流转：
     * pending → paid → shipped → completed
     *
     * @param orderId 订单ID
     * @param status  新状态
     * @param session HTTP会话
     * @return 操作结果
     */
    @PutMapping("/status")
    public Map<String, Object> updateStatus(
            @RequestParam Integer orderId,
            @RequestParam String status,
            HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return orderService.updateOrderStatus(orderId, status);
    }

    /**
     * 获取销售统计数据（管理员功能）
     * GET /api/orders/statistics
     * 
     * 返回数据包括：
     * - totalOrders：订单总数
     * - paidOrders：已支付订单数
     * - totalSales：销售总额
     * - activeUsers：活跃用户数
     *
     * @param session HTTP会话
     * @return 统计数据或错误信息
     */
    @GetMapping("/statistics")
    public Object getStatistics(HttpSession session) {
        if (!isAdmin(session)) {
            return adminOnlyResponse();
        }
        return orderService.getStatistics();
    }

    // ========== 辅助方法 ==========

    /**
     * 从Session中获取当前登录用户ID
     *
     * @param session HTTP会话
     * @return 用户ID，未登录返回null
     */
    @SuppressWarnings("unchecked")
    private Integer getCurrentUserId(HttpSession session) {
        Map<String, Object> user = (Map<String, Object>) session.getAttribute("user");
        if (user != null && user.get("id") != null) {
            return (Integer) user.get("id");
        }
        return null;
    }

    /**
     * 判断当前用户是否为管理员
     */
    @SuppressWarnings("unchecked")
    private boolean isAdmin(HttpSession session) {
        Map<String, Object> user = (Map<String, Object>) session.getAttribute("user");
        return user != null && "admin".equals(user.get("role"));
    }

    /**
     * 返回管理员权限拒绝响应
     */
    private Map<String, Object> adminOnlyResponse() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "权限不足！仅管理员可执行此操作。");
        return result;
    }
}
