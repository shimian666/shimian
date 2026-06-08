package com.example.shopp.mapper;

import com.example.shopp.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 商品数据访问接口（Mapper）
 * 对应数据库表：product
 * 
 * 提供商品的完整CRUD、搜索、筛选、统计等操作
 * 涉及与category表的联表查询以获取分类名称
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Mapper
public interface ProductMapper {

    /**
     * 查询所有在售商品列表（普通用户视角）
     * 联表查询分类名称，只显示状态为on_sale的商品
     *
     * @return 在售商品列表，每个商品包含categoryName
     */
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "WHERE p.status = 'on_sale' " +
            "ORDER BY p.create_time DESC")
    @Results({
            @Result(column = "category_name", property = "categoryName")
    })
    List<Product> findAllOnSale();

    /**
     * 查询所有商品列表（管理员视角）
     * 包含所有状态的商品（在售和下架），联表查询分类名称
     *
     * @return 所有商品的完整列表
     */
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "ORDER BY p.create_time DESC")
    @Results({
            @Result(column = "category_name", property = "categoryName")
    })
    List<Product> findAll();

    /**
     * 根据商品ID查询商品详情
     *
     * @param id 商品ID
     * @return 商品对象，包含categoryName
     */
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "WHERE p.id = #{id}")
    @Results({
            @Result(column = "category_name", property = "categoryName")
    })
    Product findById(@Param("id") Integer id);

    /**
     * 根据分类ID查询该分类下的在售商品
     *
     * @param categoryId 分类ID
     * @return 该分类下的在售商品列表
     */
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "WHERE p.category_id = #{categoryId} AND p.status = 'on_sale' " +
            "ORDER BY p.create_time DESC")
    @Results({
            @Result(column = "category_name", property = "categoryName")
    })
    List<Product> findByCategoryId(@Param("categoryId") Integer categoryId);

    /**
     * 根据关键词搜索商品
     * 在商品名称和描述中模糊匹配
     *
     * @param keyword 搜索关键词
     * @return 匹配的在售商品列表
     */
    @Select("SELECT p.*, c.name AS category_name " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id " +
            "WHERE p.status = 'on_sale' AND (p.name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR p.description LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY p.create_time DESC")
    @Results({
            @Result(column = "category_name", property = "categoryName")
    })
    List<Product> searchByName(@Param("keyword") String keyword);

    /**
     * 新增商品（管理员功能）
     *
     * @param product 包含名称、描述、价格、库存、分类ID等信息的商品对象
     * @return 受影响的行数
     */
    @Insert("INSERT INTO product(name, description, price, stock, category_id, image_url, status) " +
            "VALUES(#{name}, #{description}, #{price}, #{stock}, #{categoryId}, #{imageUrl}, 'on_sale')")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    /**
     * 更新商品信息（管理员功能）
     * 支持修改名称、描述、价格、库存、分类等所有基本信息
     *
     * @param product 包含更新数据的商品对象
     * @return 受影响的行数
     */
    @Update("UPDATE product SET name = #{name}, description = #{description}, " +
            "price = #{price}, stock = #{stock}, category_id = #{categoryId}, " +
            "image_url = #{imageUrl} WHERE id = #{id}")
    int update(Product product);

    /**
     * 更新商品状态（上架/下架）
     *
     * @param id     商品ID
     * @param status 新状态："on_sale" 或 "off_sale"
     * @return 受影响的行数
     */
    @Update("UPDATE product SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    /**
     * 减少商品库存（下单时调用）
     * 使用 WHERE stock > 0 防止超卖
     *
     * @param id       商品ID
     * @param quantity 减少的数量
     * @return 受影响的行数，0表示库存不足
     */
    @Update("UPDATE product SET stock = stock - #{quantity} WHERE id = #{id} AND stock >= #{quantity}")
    int decreaseStock(@Param("id") Integer id, @Param("quantity") Integer quantity);

    /**
     * 统计商品总数（管理员统计功能）
     *
     * @return 商品总数量
     */
    @Select("SELECT COUNT(*) FROM product")
    int countAll();

    /**
     * 统计在售商品数
     *
     * @return 在售商品数量
     */
    @Select("SELECT COUNT(*) FROM product WHERE status = 'on_sale'")
    int countOnSale();

    /**
     * 统计总库存量
     *
     * @return 所有商品的库存总和
     */
    @Select("SELECT COALESCE(SUM(stock), 0) FROM product")
    int totalStock();
}
