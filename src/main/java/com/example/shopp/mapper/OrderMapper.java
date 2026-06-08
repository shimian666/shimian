package com.example.shopp.mapper;

import com.example.shopp.entity.Order;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单数据访问接口（Mapper）
 * 对应数据库表：order_info
 * 
 * 提供订单的创建、查询、状态更新、统计分析等操作
 * 涉及与user表和product表的联表查询
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Mapper
public interface OrderMapper {

    /**
     * 创建新订单
     * 用户下单时新增一条订单记录
     *
     * @param order 包含userId、productId、quantity、totalPrice的订单对象
     * @return 受影响的行数
     */
    @Insert("INSERT INTO order_info(user_id, product_id, quantity, total_price, status) " +
            "VALUES(#{userId}, #{productId}, #{quantity}, #{totalPrice}, 'pending')")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    /**
     * 根据用户ID查询该用户的所有订单
     * 联表查询商品名称和用户名，按创建时间倒序
     *
     * @param userId 用户ID
     * @return 该用户的订单列表，包含商品名称
     */
    @Select("SELECT o.*, u.username, p.name AS product_name " +
            "FROM order_info o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN product p ON o.product_id = p.id " +
            "WHERE o.user_id = #{userId} " +
            "ORDER BY o.create_time DESC")
    @Results({
            @Result(column = "product_name", property = "productName")
    })
    List<Order> findByUserId(@Param("userId") Integer userId);

    /**
     * 查询所有订单列表（管理员功能）
     * 联表查询用户名和商品名称
     *
     * @return 所有订单的列表
     */
    @Select("SELECT o.*, u.username, p.name AS product_name " +
            "FROM order_info o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN product p ON o.product_id = p.id " +
            "ORDER BY o.create_time DESC")
    @Results({
            @Result(column = "product_name", property = "productName")
    })
    List<Order> findAll();

    /**
     * 根据订单ID查询订单详情
     *
     * @param id 订单ID
     * @return 订单对象，包含用户名和商品名称
     */
    @Select("SELECT o.*, u.username, p.name AS product_name " +
            "FROM order_info o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN product p ON o.product_id = p.id " +
            "WHERE o.id = #{id}")
    @Results({
            @Result(column = "product_name", property = "productName")
    })
    Order findById(@Param("id") Integer id);

    /**
     * 更新订单状态
     * 管理员可据此处理订单流程
     *
     * @param id     订单ID
     * @param status 新状态：paid/shipped/completed/cancelled
     * @return 受影响的行数
     */
    @Update("UPDATE order_info SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    /**
     * 统计已支付状态的订单数量
     * 用于计算销售额统计
     *
     * @return 已支付订单数量
     */
    @Select("SELECT COUNT(*) FROM order_info WHERE status IN ('paid','shipped','completed')")
    int countPaidOrders();

    /**
     * 统计销售额总和
     * 计算所有非取消状态订单的总金额
     *
     * @return 销售额总计
     */
    @Select("SELECT COALESCE(SUM(total_price), 0) FROM order_info WHERE status IN ('paid','shipped','completed')")
    BigDecimal totalSales();

    /**
     * 统计订单总数
     *
     * @return 所有订单的总数量
     */
    @Select("SELECT COUNT(*) FROM order_info")
    int countAll();

    /**
     * 统计活跃用户数（有过订单的用户）
     *
     * @return 活跃用户数量
     */
    @Select("SELECT COUNT(DISTINCT user_id) FROM order_info")
    int countActiveUsers();
}
