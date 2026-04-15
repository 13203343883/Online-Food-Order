package com.foodorder.mapper;

import com.foodorder.entity.Food;
import org.apache.ibatis.annotations.*;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Mapper
public interface FoodInfoMapper {
    @Select("SELECT  * FROM  food_info")
    public List<Food> SelectAllFood();

    @Select("SELECT  * from  food_info where  FoodID=#{id}")
    public Food SelectFoodById(int id);

    @Insert("INSERT INTO food_info (Foodname, price, foodid, PNG, Description) " +
            "VALUES (#{Foodname}, #{price}, #{foodid}, #{PNG}, #{Description})")
    public int insert(Food food);

    @Delete("DELETE FROM food_info WHERE foodid = #{id}")
    public int delete(int id);

    @Update("    UPDATE food_info SET " +
            "    Foodname = #{Foodname}," +
            "    price = #{price}," +
            "    PNG = #{PNG}," +
            "    Description = #{Description}" +
            "    WHERE foodid = #{foodid}")
    public int update(Food food);

}
