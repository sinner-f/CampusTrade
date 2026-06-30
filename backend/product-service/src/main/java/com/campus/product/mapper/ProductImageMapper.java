package com.campus.product.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.product.entity.ProductImage;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductImageMapper extends BaseMapper<ProductImage> {
    default List<ProductImage> selectByProductId(Long productId) {
        return selectList(new LambdaQueryWrapper<ProductImage>()
            .eq(ProductImage::getProductId, productId)
            .orderByAsc(ProductImage::getSortOrder));
    }
}
