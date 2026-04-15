<template>
    
    <!-- 轮换走马灯 -->
     <div class="Shower">
<el-carousel trigger="click" height="300px" autoplay >    
      <el-carousel-item v-for="item in ShowerPNG" :key="item">
      <img :src="item" style="width: 100%; height: 100%;" />  
      </el-carousel-item>
    </el-carousel>
</div>
        
    <!-- 菜品展示 -->
     <div class="FoodShow">
    <el-row :gutter="20">    
    <el-col :span="6" v-for="Food in FoodList" :key="Food.foodid">
      <el-card :body-style="{ padding: '10px' }" shadow="hover" padding="10px" style="margin-top: 20px;">

        <img :src="`../public/Food%20(${Food.foodid}).png`"  class="image" style="width: 100%; height: 150px; object-fit: cover;" />



        <div style="padding: 5px;">
          <h3>{{ Food.Foodname }}</h3>
          <p>价格 {{ Food.price.toFixed(2) }}￥</p>

          <router-link :to="`/home/foods/${Food.foodid}`">
          <el-button type="primary" style="width: 40%;">
          查看详情
        </el-button>
        </router-link>
        </div>
      </el-card>
    </el-col>
  </el-row>
  </div>
</template>

<script setup>

import router from '@/router';
import axios from 'axios';
import { createApp, h, onMounted, ref } from 'vue';
import {foodApi} from "@/api/foodApi.js";

const ShowerPNG=ref([
  "../public/Show1.png",
  "../public/Show2.png",
  "../public/Show3.png",
  "../public/Show4.png"
])

const FoodList=ref([]);
onMounted(() => {
  foodApi.getFoodList().then(data => {
    FoodList.value=data;
  }).catch(error => {
    console.error('加载失败:', error)
  })
});


</script>

<style>
  .el-carousel{
    width:70vw;
    margin: auto;
    box-shadow: 20px 20px 50px rgba(0, 0, 0, 0.1);
  }

.el-row {
  width: 70vw;
  margin: 0;
  box-shadow: 20px 20px 50px rgba(0, 0, 0, 0.1);
  border-radius: 0;
  background-color: white;
  
}
.FoodShow{
  margin-top: 0%;
  display: flex;
  justify-content: center;

}
.Shower{
  margin-bottom: 0px;

}
</style>