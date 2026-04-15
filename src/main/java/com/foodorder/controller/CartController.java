package com.foodorder.controller;

import com.foodorder.dto.CartAddDTO;
import com.foodorder.dto.CartUpdateDTO;
import com.foodorder.service.CartService;
import com.foodorder.util.Result;
import com.foodorder.VO.CartItemVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    @Resource
    private CartService cartService;

    /**
     * 加购菜品
     */
    @PostMapping("/add")
    public Result<Void> addCart(@Valid @RequestBody CartAddDTO addDTO) {
        cartService.addCart(addDTO);
        return Result.success();
    }

    /**
     * 查询购物车列表
     */
    @GetMapping("/list")
    public Result<List<CartItemVO>> getCartList(@RequestParam String userName) {
        List<CartItemVO> cartList = cartService.getCartByUserName(userName);
        return Result.success(cartList);
    }

    /**
     * 修改菜品数量
     */
    @PutMapping("/update")
    public Result<Void> updateQuantity(@Valid @RequestBody CartUpdateDTO updateDTO) {
        cartService.updateQuantity(updateDTO);
        return Result.success();
    }

    /**
     * 删除单个菜品
     */
    @DeleteMapping("/delete")
    public Result<Void> deleteItem(
            @RequestParam String userName,
            @RequestParam Integer foodId
    ) {
        cartService.deleteFood(userName, foodId);
        return Result.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Void> clearCart(@RequestParam String userName) {
        cartService.clearCart(userName);
        return Result.success();
    }
}

