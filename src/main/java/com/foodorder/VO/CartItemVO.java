package com.foodorder.VO;

import  lombok.Data;


@Data
public class CartItemVO {
    private Integer foodId;       // 菜品ID
    private String description;   // 菜品规格（如{"flavor":"微辣","portion":"大份"}）

    // 2. 展示字段（前端页面渲染用）
    private String foodName;   // 菜品名称（从数据库菜品表查）
    private String foodImg;    // 菜品图片地址（从数据库菜品表查）
    private Integer quantity;  // 加购数量（从Redis取）
    //private String specDesc;   // 规格描述（可选，如“微辣+大份”，前端可解析specJson，也可后端拼接）
    private Double price; // 菜品实时价格（从数据库查，避免Redis缓存过期）
    //private Integer isOutStock; // 是否售罄（0-否，1-是，从数据库查）
    private Double subtotal;

}
