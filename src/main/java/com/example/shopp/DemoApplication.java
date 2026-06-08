package com.example.shopp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 商品管理系统 - Spring Boot启动类
 * 
 * 系统功能概述：
 * 1. 用户管理：注册、登录、角色区分（管理员/普通用户）
 * 2. 商品管理：商品的增删改查、上下架、库存管理
 * 3. 分类管理：商品分类的维护
 * 4. 订单管理：用户下单、管理员处理订单
 * 5. 统计报表：销售数据统计与分析
 *
 * @author 蒲喜龙
 * @version 1.0.0
 * @date 2026-06-07
 */
@SpringBootApplication
// 扫描MyBatis Mapper接口，使其被Spring容器管理
@MapperScan("com.example.shopp.mapper")
public class DemoApplication {


    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);

    }
}
