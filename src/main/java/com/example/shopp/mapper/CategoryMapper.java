package com.example.shopp.mapper;

import com.example.shopp.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 商品分类数据访问接口（Mapper）
 * 对应数据库表：category
 * 
 * 提供分类的CRUD操作，支持级联查询商品数量
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Mapper
public interface CategoryMapper {

    /**
     * 查询所有分类列表
     * 按创建时间倒序排列
     *
     * @return 所有分类的列表
     */
    @Select("SELECT * FROM category ORDER BY create_time DESC")
    List<Category> findAll();

    /**
     * 根据分类ID查询单个分类信息
     *
     * @param id 分类ID
     * @return 分类对象，不存在则返回null
     */
    @Select("SELECT * FROM category WHERE id = #{id}")
    Category findById(@Param("id") Integer id);

    /**
     * 新增商品分类
     *
     * @param category 分类对象（包含name和description）
     * @return 受影响的行数
     */
    @Insert("INSERT INTO category(name, description) VALUES(#{name}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    /**
     * 更新分类信息
     * 支持修改分类名称和描述
     *
     * @param category 包含更新数据的分类对象
     * @return 受影响的行数
     */
    @Update("UPDATE category SET name = #{name}, description = #{description} WHERE id = #{id}")
    int update(Category category);

    /**
     * 删除分类
     * 注意：由于product表的category_id设置了ON DELETE SET NULL，
     * 删除分类后，关联商品的category_id会被设为NULL
     *
     * @param id 要删除的分类ID
     * @return 受影响的行数
     */
    @Delete("DELETE FROM category WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);

    /**
     * 统计某分类下的商品数量
     * 用于判断是否可以安全删除分类
     *
     * @param categoryId 分类ID
     * @return 该分类下的商品数量
     */
    @Select("SELECT COUNT(*) FROM product WHERE category_id = #{categoryId}")
    int countProductsByCategory(@Param("categoryId") Integer categoryId);
}
