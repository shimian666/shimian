package com.example.shopp.service;

import com.example.shopp.entity.Order;
import com.example.shopp.entity.Product;
import com.example.shopp.mapper.OrderMapper;
import com.example.shopp.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单业务逻辑服务类
 * 
 * 负责订单相关的核心业务：
 * 1. 创建订单（含库存扣减，使用事务保证数据一致性）
 * 2. 查询个人订单
 * 3. 管理所有订单（管理员）
 * 4. 更新订单状态（管理员处理订单流程）
 * 5. 销售统计分析（管理员）
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Service
public class OrderService {

    /** 注入OrderMapper数据访问对象 */
    @Autowired
    private OrderMapper orderMapper;

    /** 注入ProductMapper用于下单时查询商品信息和扣减库存 */
    @Autowired
    private ProductMapper productMapper;

    /**
     * 创建订单（用户下单）
     * 
     * 使用@Transactional注解确保以下操作在同一事务中执行：
     * 1. 查询商品信息（验证商品是否存在、是否在售）
     * 2. 检查库存是否充足
     * 3. 扣减商品库存
     * 4. 创建订单记录
     * 如果任一步骤失败，已执行的操作会回滚，保证数据一致性
     *
     * @param userId    下单用户ID
     * @param productId 商品ID
     * @param quantity  购买数量
     * @return 包含success和message的结果Map
     */
    @Transactional  // 声明事务：方法内所有数据库操作要么全部成功，要么全部回滚
    public Map<String, Object> createOrder(Integer userId, Integer productId, Integer quantity) {
        Map<String, Object> result = new HashMap<>();

        // 第一步：验证参数
        if (quantity == null || quantity <= 0) {
            result.put("success", false);
            result.put("message", "购买数量必须大于0！");
            return result;
        }

        // 第二步：查询商品信息
        Product product = productMapper.findById(productId);
        if (product == null) {
            result.put("success", false);
            result.put("message", "商品不存在！");
            return result;
        }
        // 检查商品状态是否为在售
        if (!"on_sale".equals(product.getStatus())) {
            result.put("success", false);
            result.put("message", "该商品已下架，无法购买！");
            return result;
        }
        // 检查库存是否充足
        if (product.getStock() < quantity) {
            result.put("success", false);
            result.put("message", "库存不足！当前库存：" + product.getStock());
            return result;
        }

        // 第三步：扣减库存
        // decreaseStock方法使用 WHERE stock >= #{quantity} 条件防止超卖
        int stockResult = productMapper.decreaseStock(productId, quantity);
        if (stockResult <= 0) {
            result.put("success", false);
            result.put("message", "库存扣减失败，可能库存已被其他用户抢先购买！");
            return result;  // 触发事务回滚
        }

        // 第四步：计算总价并创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setQuantity(quantity);
        // 总价 = 单价 × 数量
        BigDecimal totalPrice = product.getPrice().multiply(new BigDecimal(quantity));
        order.setTotalPrice(totalPrice);

        int rows = orderMapper.insert(order);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "下单成功！订单总价：¥" + totalPrice);
            result.put("data", order);
        } else {
            // 理论上不会走到这里，但做防御性处理
            throw new RuntimeException("订单创建失败！");
        }

        return result;
    }

    /**
     * 查询用户的所有订单
     *
     * @param userId 用户ID
     * @return 该用户的订单列表
     */
    public List<Order> getUserOrders(Integer userId) {
        return orderMapper.findByUserId(userId);
    }

    /**
     * 查询所有订单（管理员功能）
     *
     * @return 所有订单列表
     */
    public List<Order> getAllOrders() {
        return orderMapper.findAll();
    }

    /**
     * 更新订单状态（管理员处理订单）
     * 管理员可将订单状态更新为：paid（已支付）、shipped（已发货）、completed（已完成）
     *
     * @param orderId 订单ID
     * @param status  新状态
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> updateOrderStatus(Integer orderId, String status) {
        Map<String, Object> result = new HashMap<>();

        // 校验状态值
        String[] validStatuses = {"paid", "shipped", "completed", "cancelled"};
        boolean isValid = false;
        for (String s : validStatuses) {
            if (s.equals(status)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            result.put("success", false);
            result.put("message", "无效的订单状态！");
            return result;
        }

        int rows = orderMapper.updateStatus(orderId, status);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "订单状态更新成功！");
        } else {
            result.put("success", false);
            result.put("message", "更新失败，订单可能不存在！");
        }

        return result;
    }

    /**
     * 用户取消订单
     * 只有状态为"pending"（待处理）的订单可以取消
     *
     * @param orderId 订单ID
     * @param userId  用户ID（用于验证订单归属）
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> cancelOrder(Integer orderId, Integer userId) {
        Map<String, Object> result = new HashMap<>();

        // 查询订单确认归属
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            result.put("success", false);
            result.put("message", "订单不存在！");
            return result;
        }
        // 验证订单是否属于当前用户
        if (!order.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "无权操作此订单！");
            return result;
        }
        // 只有待处理状态的订单可以取消
        if (!"pending".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "只能取消待处理状态的订单！");
            return result;
        }

        int rows = orderMapper.updateStatus(orderId, "cancelled");
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "订单已取消！");
        } else {
            result.put("success", false);
            result.put("message", "取消失败！");
        }

        return result;
    }

    /**
     * 获取销售统计数据（管理员统计功能）
     * 包含：订单总数、已支付订单数、销售总额、活跃用户数
     *
     * @return 统计数据的Map
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orderMapper.countAll());          // 订单总数
        stats.put("paidOrders", orderMapper.countPaidOrders());    // 已支付订单数
        stats.put("totalSales", orderMapper.totalSales());         // 销售总额
        stats.put("activeUsers", orderMapper.countActiveUsers());  // 活跃用户数
        return stats;
    }
}
