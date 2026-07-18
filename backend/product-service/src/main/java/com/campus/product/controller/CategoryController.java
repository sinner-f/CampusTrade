package com.campus.product.controller;

import com.campus.common.result.Result;
import com.campus.product.dto.CategoryResponse;
import com.campus.product.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<List<CategoryResponse>> list() {
        return Result.success(productService.listCategories());
    }
}
