package com.example.shopp.service;

import com.example.shopp.entity.Category;
import com.example.shopp.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品分类业务逻辑服务类
 * 
 * 负责分类的增删改查操作
 * 删除分类前会检查该分类下是否有关联商品
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Service
public class CategoryService {

    /** 注入CategoryMapper数据访问对象 */
    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取所有分类列表
     *
     * @return 分类列表
     */
    public List<Category> findAll() {
        return categoryMapper.findAll();
    }

    /**
     * 根据ID获取分类详情
     *
     * @param id 分类ID
     * @return 分类对象
     */
    public Category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    /**
     * 新增商品分类
     * 校验分类名称不能为空
     *
     * @param category 分类对象
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> add(Category category) {
        Map<String, Object> result = new HashMap<>();
        
        // 校验分类名称
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "分类名称不能为空！");
            return result;
        }
        
        // 执行插入
        int rows = categoryMapper.insert(category);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "分类添加成功！");
            result.put("data", category);
        } else {
            result.put("success", false);
            result.put("message", "添加失败！");
        }
        
        return result;
    }

    /**
     * 更新分类信息
     *
     * @param category 包含更新数据的分类对象
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> update(Category category) {
        Map<String, Object> result = new HashMap<>();
        
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "分类名称不能为空！");
            return result;
        }
        
        int rows = categoryMapper.update(category);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "分类更新成功！");
        } else {
            result.put("success", false);
            result.put("message", "更新失败，分类可能不存在！");
        }
        
        return result;
    }

    /**
     * 删除分类
     * 删除前检查：如果该分类下有关联商品，则提示用户
     *
     * @param id 要删除的分类ID
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> delete(Integer id) {
        Map<String, Object> result = new HashMap<>();
        
        // 检查该分类下是否还有商品
        int productCount = categoryMapper.countProductsByCategory(id);
        if (productCount > 0) {
            result.put("success", false);
            result.put("message", "该分类下还有 " + productCount + " 个商品，无法删除！请先移除或转移商品。");
            return result;
        }
        
        // 执行删除
        int rows = categoryMapper.deleteById(id);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "分类删除成功！");
        } else {
            result.put("success", false);
            result.put("message", "删除失败，分类不存在！");
        }
        
        return result;
    }
}
