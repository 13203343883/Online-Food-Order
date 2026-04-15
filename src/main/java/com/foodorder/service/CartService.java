package com.foodorder.service;

import com.foodorder.dto.CartAddDTO;
import com.foodorder.dto.CartUpdateDTO;
import com.foodorder.entity.CartItem;
import com.foodorder.VO.CartItemVO;

import java.util.List;

public interface CartService {
    List<CartItemVO> getCartByUserName(String userName);
    void addCart(CartAddDTO addDTO);
    void deleteFood(String userName, Integer foodId);
    void updateQuantity(CartUpdateDTO updateDTO);
    void clearCart(String userName);
}
