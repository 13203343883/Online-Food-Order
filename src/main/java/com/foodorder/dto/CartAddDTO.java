package com.foodorder.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartAddDTO {
    // 用户ID（必填）
    @NotBlank(message = "用户ID不能为空")
    private String userName;
    // 菜品ID（必填）
    @NotNull(message = "菜品ID不能为空")
    private Integer foodId;
    // 菜品名称（必填）
    @NotBlank(message = "菜品名称不能为空")
    private String foodName;
    // 规格JSON（如{"flavor":"微辣"}）
    @NotBlank(message = "规格不能为空")
    private String description;
    // 单价（必填）
    @NotNull(message = "单价不能为空")
    private Double price;
    // 数量（必填，最小1）
    @Min(value = 1, message = "数量不能小于1")
    private Integer quantity;
}