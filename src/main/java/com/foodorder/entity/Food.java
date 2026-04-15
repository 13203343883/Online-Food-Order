package com.foodorder.entity;

public class Food {
    public String Foodname;
    public int price;
    private  int foodid;
    public String PNG;
    public  String Description;

    public String getDescription() {
        return Description;
    }

    public void setDescription(String description) {
        Description = description;
    }

    public String getFoodname() {
        return Foodname;
    }

    public void setFoodname(String foodname) {
        this.Foodname = foodname;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getFoodid() {
        return foodid;
    }

    public void setFoodid(int foodid) {
        this.foodid = foodid;
    }

    public String getPNG() {
        return PNG;
    }

    public void setPNG(String PNG) {
        this.PNG = PNG;
    }

    @Override
    public String toString() {
        return "Food{" +
                "Foodname='" + Foodname + '\'' +
                ", price=" + price +
                ", foodid=" + foodid +
                ", PNG='" + PNG + '\'' +
                '}';
    }

}
