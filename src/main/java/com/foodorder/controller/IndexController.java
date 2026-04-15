package com.foodorder.controller;

import com.foodorder.entity.Admin;
import com.foodorder.entity.Food;
import com.foodorder.mapper.AdminMapper;
import com.foodorder.mapper.FoodInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class IndexController {
    @Autowired
    private FoodInfoMapper foodInfoMapper;
    @Autowired
    private AdminMapper adminMapper;

    @GetMapping("/Food")
    public List<Food> GetFoodName() {
        List<Food> foods = foodInfoMapper.SelectAllFood();//这意味着已经可以从数据库中获取数据.
        System.out.println(foods);
        return foods;
    }
    @GetMapping("/Food/{id}")
    public Food GetFoodInfo(@PathVariable("id") int id) {
    return   foodInfoMapper.SelectFoodById(id);
    }

    @PostMapping("/Manage/Food/add")
    public Food addFood(@RequestBody Food food) {
        try {
            foodInfoMapper.insert(food);
            System.out.println(food);
            return food;
        } catch (Exception e) {
            e.printStackTrace();
            return food;
        }
    }
    @DeleteMapping("/Manage/Food/delete/{id}")
    public String deleteFood(@PathVariable("id") int id) {
        try {
            foodInfoMapper.delete(id);
            return "删除成功";
        } catch (Exception e) {
            return "删除失败";
        }
    }
    @PutMapping("/Manage/Food/update")
    public String updateFood(@RequestBody Food food) {
        try {
            foodInfoMapper.update(food);
            return "修改成功";
        }catch (Exception e) {
            return "删除失败";
        }
    }

    @GetMapping("/Manage")
    public List<Admin> selectAllAdmin() {
        List<Admin> admins = adminMapper.selectAll();
        System.out.println("GetAdmin成功");
        return admins;
    }


}
