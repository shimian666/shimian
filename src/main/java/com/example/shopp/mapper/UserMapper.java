package com.example.shopp.mapper;

import com.example.shopp.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户数据访问接口（Mapper）
 * 使用MyBatis注解方式定义SQL操作
 * 
 * 对应数据库表：user
 * 提供用户的增删改查基础操作
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Mapper
public interface UserMapper {

    /**
     * 用户登录验证
     * 根据用户名和密码查询匹配的用户记录
     *
     * @param username 登录用户名
     * @param password 登录密码
     * @return 匹配的用户对象，如果用户名或密码错误则返回null
     */
    @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
    User login(@Param("username") String username, @Param("password") String password);

    /**
     * 根据用户ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户对象，不存在则返回null
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(@Param("id") Integer id);

    /**
     * 根据用户名查询用户（用于注册时检查用户名是否已存在）
     *
     * @param username 要查询的用户名
     * @return 已存在的用户对象，不存在则返回null
     */
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    /**
     * 注册新用户
     * 插入一条新的用户记录，ID由数据库自动生成
     *
     * @param user 包含用户名、密码、角色等信息的用户对象
     * @return 受影响的行数，1表示插入成功
     */
    @Insert("INSERT INTO user(username, password, role, real_name, phone) " +
            "VALUES(#{username}, #{password}, #{role}, #{realName}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    // 启用自动生成主键回填，将生成的id设置到user对象的id属性中
    int insert(User user);

    /**
     * 查询所有用户列表（管理员功能）
     * 用于管理员查看系统中所有注册用户
     *
     * @return 所有用户的列表
     */
    @Select("SELECT * FROM user ORDER BY create_time DESC")
    List<User> findAllUsers();

    /**
     * 统计注册用户总数（管理员统计功能）
     *
     * @return 用户总数量
     */
    @Select("SELECT COUNT(*) FROM user")
    int countAll();
}
