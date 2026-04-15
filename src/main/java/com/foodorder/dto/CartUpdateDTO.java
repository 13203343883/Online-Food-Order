package com.foodorder.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
/**
 * 修改购物车数量入参
 */
@Data
public class CartUpdateDTO {
    @NotBlank(message = "用户ID不能为空")
    private String userName;
    @NotNull(message = "菜品ID不能为空")
    private Integer foodId;
    @Min(value = 1, message = "数量不能小于1")
    private Integer quantity;
}