package com.example.shopp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 商品分类实体类
 * 对应数据库表：category
 * 
 * 分类用于对商品进行分组管理，如"电子产品""食品饮料"等
 * 一个分类下可以有多个商品（一对多关系）
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    /** 分类ID，主键，自增 */
    private Integer id;
    
    /** 分类名称，唯一，如"电子产品""食品饮料"等 */
    private String name;
    
    /** 分类描述信息，简要说明该分类的范围 */
    private String description;
    
    /** 分类创建时间 */
    private LocalDateTime createTime;
}
