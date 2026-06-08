package com.example.shopp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：user
 * 
 * 角色说明：
 * - admin：管理员，拥有系统全部权限（商品管理、订单处理、统计分析等）
 * - user：普通用户，可以浏览商品、下单购买、查看自己的订单
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Data                       // Lombok注解：自动生成getter、setter、toString、equals、hashCode
@NoArgsConstructor          // 生成无参构造方法
@AllArgsConstructor         // 生成全参构造方法
public class User {

    /** 用户ID，主键，自增 */
    private Integer id;
    
    /** 用户名，唯一，用于系统登录 */
    private String username;
    
    /** 登录密码 */
    private String password;
    
    /** 
     * 用户角色
     * 可选值："admin"（管理员）、"user"（普通用户）
     */
    private String role;
    
    /** 用户真实姓名，可选填写 */
    private String realName;
    
    /** 联系电话，可选填写 */
    private String phone;
    
    /** 账户创建时间 */
    private LocalDateTime createTime;
}
