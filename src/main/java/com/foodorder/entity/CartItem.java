package com.foodorder.entity;

import lombok.Data;

@Data
public class CartItem {
    private Integer id;
    private String userName;
    private Integer foodId;
    private String description;
    private Integer quantity;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName=userName;
    }

    public Integer getFoodId() {
        return foodId;
    }

    public void setFoodId(Integer food_id) {
        this.foodId = food_id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
