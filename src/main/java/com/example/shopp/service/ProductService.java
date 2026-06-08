package com.example.shopp.service;

import com.example.shopp.entity.Product;
import com.example.shopp.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品业务逻辑服务类
 * 
 * 负责商品相关的核心业务：
 * 1. 商品浏览（普通用户可查看在售商品）
 * 2. 商品管理（管理员可增删改查、上下架）
 * 3. 商品搜索
 * 4. 商品统计
 *
 * @author 蒲喜龙
 * @version 1.0.0
 */
@Service
public class ProductService {

    /** 注入ProductMapper数据访问对象 */
    @Autowired
    private ProductMapper productMapper;

    /**
     * 获取所有在售商品（普通用户视角）
     * 只返回状态为"on_sale"的商品
     *
     * @return 在售商品列表
     */
    public List<Product> getOnSaleProducts() {
        return productMapper.findAllOnSale();
    }

    /**
     * 获取所有商品（管理员视角）
     * 返回所有状态的商品
     *
     * @return 全部商品列表
     */
    public List<Product> getAllProducts() {
        return productMapper.findAll();
    }

    /**
     * 根据ID获取商品详情
     *
     * @param id 商品ID
     * @return 商品对象
     */
    public Product getById(Integer id) {
        return productMapper.findById(id);
    }

    /**
     * 根据分类ID获取该分类下的在售商品
     *
     * @param categoryId 分类ID
     * @return 该分类下的在售商品列表
     */
    public List<Product> getByCategory(Integer categoryId) {
        return productMapper.findByCategoryId(categoryId);
    }

    /**
     * 根据关键词搜索商品
     * 在商品名称和描述中进行模糊匹配
     *
     * @param keyword 搜索关键词
     * @return 匹配的商品列表
     */
    public List<Product> search(String keyword) {
        return productMapper.searchByName(keyword);
    }

    /**
     * 新增商品（管理员功能）
     * 校验必填字段后再执行插入
     *
     * @param product 商品对象
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> add(Product product) {
        Map<String, Object> result = new HashMap<>();
        
        // 校验商品名称
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "商品名称不能为空！");
            return result;
        }
        // 校验商品价格
        if (product.getPrice() == null || product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            result.put("success", false);
            result.put("message", "商品价格必须大于0！");
            return result;
        }
        // 校验库存
        if (product.getStock() == null || product.getStock() < 0) {
            result.put("success", false);
            result.put("message", "库存数量不能为负数！");
            return result;
        }
        
        int rows = productMapper.insert(product);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "商品添加成功！");
            result.put("data", product);
        } else {
            result.put("success", false);
            result.put("message", "添加失败！");
        }
        
        return result;
    }

    /**
     * 更新商品信息（管理员功能）
     *
     * @param product 包含更新数据的商品对象
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> update(Product product) {
        Map<String, Object> result = new HashMap<>();
        
        // 校验必填字段
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "商品名称不能为空！");
            return result;
        }
        if (product.getPrice() == null || product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            result.put("success", false);
            result.put("message", "商品价格必须大于0！");
            return result;
        }
        
        int rows = productMapper.update(product);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "商品更新成功！");
        } else {
            result.put("success", false);
            result.put("message", "更新失败，商品可能不存在！");
        }
        
        return result;
    }

    /**
     * 切换商品上下架状态（管理员功能）
     *
     * @param id 商品ID
     * @param status 新状态："on_sale"或"off_sale"
     * @return 包含success和message的结果Map
     */
    public Map<String, Object> updateStatus(Integer id, String status) {
        Map<String, Object> result = new HashMap<>();
        
        // 校验状态值合法性
        if (!"on_sale".equals(status) && !"off_sale".equals(status)) {
            result.put("success", false);
            result.put("message", "无效的商品状态！");
            return result;
        }
        
        int rows = productMapper.updateStatus(id, status);
        if (rows > 0) {
            String statusText = "on_sale".equals(status) ? "上架" : "下架";
            result.put("success", true);
            result.put("message", "商品已" + statusText + "！");
        } else {
            result.put("success", false);
            result.put("message", "操作失败，商品可能不存在！");
        }
        
        return result;
    }

    /**
     * 获取商品统计信息（管理员统计功能）
     *
     * @return 包含商品总数、在售数、库存总量的Map
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productMapper.countAll());      // 商品总数
        stats.put("onSaleProducts", productMapper.countOnSale());  // 在售商品数
        stats.put("totalStock", productMapper.totalStock());       // 总库存量
        return stats;
    }
}
