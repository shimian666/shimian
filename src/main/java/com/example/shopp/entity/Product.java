package com.example.shopp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类
 * 对应数据库表：product
 * 
 * 存储商品的完整信息，包括名称、价格、库存、分类等
 * 外键 category_id 关联 category 表的 id
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    /** 商品ID，主键，自增 */
    private Integer id;
    
    /** 商品名称 */
    private String name;
    
    /** 商品详细描述 */
    private String description;
    
    /** 商品单价，使用BigDecimal保证金额精度 */
    private BigDecimal price;
    
    /** 库存数量 */
    private Integer stock;
    
    /** 所属分类ID，外键，关联category表 */
    private Integer categoryId;
    
    /** 商品图片URL地址 */
    private String imageUrl;
    
    /** 
     * 商品状态
     * "on_sale"：在售状态，用户可见可购买
     * "off_sale"：下架状态，用户不可见
     */
    private String status;
    
    /** 商品创建时间 */
    private LocalDateTime createTime;
    
    // ===== 以下为联表查询时的扩展字段，非数据库字段 =====
    
    /** 分类名称（联表查询category表时填充），仅用于前端展示 */
    private String categoryName;
}
