package com.campus.product.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.product.entity.ProductCategory;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
    default boolean existsEnabledByCode(String code) {
        return selectCount(new LambdaQueryWrapper<ProductCategory>()
            .eq(ProductCategory::getCode, code)
            .eq(ProductCategory::getEnabled, 1)) > 0;
    }

    default List<ProductCategory> selectEnabledOrdered() {
        return selectList(new LambdaQueryWrapper<ProductCategory>()
            .eq(ProductCategory::getEnabled, 1)
            .orderByAsc(ProductCategory::getSortOrder)
            .orderByAsc(ProductCategory::getId));
    }
}
