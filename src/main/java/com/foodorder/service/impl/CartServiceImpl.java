package com.foodorder.service.impl;

import com.foodorder.dto.CartAddDTO;
import com.foodorder.dto.CartUpdateDTO;
import com.foodorder.service.CartService;
import com.foodorder.VO.CartItemVO;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 购物车服务实现（内存数组版，后续可替换为Redis/MySQL）
 */
@Service
public class CartServiceImpl implements CartService {
    // 内存存储：key=userName，value=购物车列表（ConcurrentHashMap保证线程安全）
    private final Map<String, List<CartItemVO>> cartMap = new ConcurrentHashMap<>();

    @Override
    public void addCart(CartAddDTO addDTO) {
        // 1. 获取用户购物车列表（无则初始化）
        List<CartItemVO> cartList = cartMap.getOrDefault(addDTO.getUserName(), new ArrayList<>());
        // 2. 查找是否已存在同规格菜品
        //System.out.println(addDTO.getUserName()+"  "+addDTO.getFoodName());
        Optional<CartItemVO> existItem = cartList.stream()
                .filter(item -> item.getFoodId().equals(addDTO.getFoodId())
                        && item.getDescription().equals(addDTO.getDescription()))
                .findFirst();
        // 3. 存在则累加数量，不存在则新增
        if (existItem.isPresent()) {
            CartItemVO item = existItem.get();
            item.setQuantity(item.getQuantity() + addDTO.getQuantity());
            item.setSubtotal(item.getPrice() * item.getQuantity());
        } else {
            CartItemVO newItem = new CartItemVO();
            newItem.setFoodId(addDTO.getFoodId());
            newItem.setFoodName(addDTO.getFoodName());
            newItem.setDescription(addDTO.getDescription());
            newItem.setPrice(addDTO.getPrice());
            newItem.setQuantity(addDTO.getQuantity());
            newItem.setSubtotal(addDTO.getPrice() * addDTO.getQuantity());
            cartList.add(newItem);
        }
        // 4. 存回Map
        cartMap.put(addDTO.getUserName(), cartList);

    }

    @Override
    public List<CartItemVO> getCartByUserName(String userName) {
        // 返回用户购物车列表（无则返回空列表）
        return cartMap.getOrDefault(userName, new ArrayList<>());
    }

    @Override
    public void updateQuantity(CartUpdateDTO updateDTO) {
        List<CartItemVO> cartList = cartMap.get(updateDTO.getUserName());
        if (cartList == null) {
            throw new RuntimeException("购物车为空");
        }
        // 查找菜品并修改数量
        cartList.stream()
                .filter(item -> item.getFoodId().equals(updateDTO.getFoodId())
                        )
                .findFirst()
                .ifPresent(item -> {
                    item.setQuantity(updateDTO.getQuantity());
                    item.setSubtotal(item.getPrice() * updateDTO.getQuantity());
                });
        cartMap.put(updateDTO.getUserName(), cartList);
    }

    @Override
    public void deleteFood(String userName, Integer foodId) {
        List<CartItemVO> cartList = cartMap.get(userName);
        if (cartList == null) {
            return;
        }
        // 删除指定菜品
        cartList.removeIf(item -> item.getFoodId().equals(foodId)
                );
    }

    @Override
    public void clearCart(String userName) {
        // 清空用户购物车
        cartMap.remove(userName);
    }
}
