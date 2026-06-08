package com.example.shopp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * 对应数据库表：order_info
 * 
 * 存储用户下单记录
 * 外键 user_id 关联 user 表
 * 外键 product_id 关联 product 表
 * 
 * 订单状态流转：
 * pending(待处理) → paid(已支付) → shipped(已发货) → completed(已完成)
 * 任何非completed状态都可 → cancelled(已取消)
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    /** 订单ID，主键，自增 */
    private Integer id;
    
    /** 下单用户ID，外键，关联user表 */
    private Integer userId;
    
    /** 商品ID，外键，关联product表 */
    private Integer productId;
    
    /** 购买数量 */
    private Integer quantity;
    
    /** 订单总价 = 商品单价 × 数量 */
    private BigDecimal totalPrice;
    
    /** 
     * 订单状态
     * "pending"   - 待处理（用户已提交，管理员尚未处理）
     * "paid"      - 已支付
     * "shipped"   - 已发货
     * "completed" - 已完成
     * "cancelled" - 已取消
     */
    private String status;
    
    /** 订单创建时间 */
    private LocalDateTime createTime;
    
    // ===== 以下为联表查询时的扩展字段 =====
    
    /** 下单用户名（联表查询user表时填充），仅用于前端展示 */
    private String username;
    
    /** 商品名称（联表查询product表时填充），仅用于前端展示 */
    private String productName;
}
