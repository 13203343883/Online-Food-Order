<script setup>
import axios from 'axios';
import { onMounted, ref } from 'vue';
import {foodApi} from "@/api/foodApi.js";
import {useCartStore} from "@/stores/cartStore.js";
const store = useCartStore()


const props=defineProps({
  id:{
    type:Number,
    required:true,
    default: 0
  }
});
const foodInfo=ref(null);

onMounted(() => {
  foodApi.getFoodDetail(props.id).then(data => {
    foodInfo.value = data;

  }).catch(error => {
    console.error('加载失败:', error)

  });
});
</script>


<!-- 修改 <template> 中的结构 -->
<template>
  <div class="info-container">
    <div v-if="foodInfo" class="food-info">
      <el-container class="food-container">
        <el-main class="image-section">
          <img :src="`/Food (${foodInfo.foodid}).png`" alt="Food Image" class="food-image"/>
        </el-main>
        <el-aside class="info-section">

          <h2>{{ foodInfo.Foodname }}</h2>
          <p class="description">  {{ foodInfo.Description }}</p>
          <p class="price">Price: {{ foodInfo.price.toFixed(2) }}￥</p>


                <el-button type="primary" round @click="store.addCart(foodInfo.foodid,foodInfo.Foodname,foodInfo.Description,foodInfo.price,1)">添加到购物车</el-button>
        </el-aside>
      </el-container>
    </div>
    <div v-else class="loading">
      Loading...
    </div>
  </div>
</template>

<!-- 修改 <style> -->
<style scoped>
.info-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
}

.food-info {
  background-color: white;
  width: 80%;
  max-width: 1000px;
  border-radius: 12px;
  box-shadow: 20px 20px 50px rgba(0, 0, 0, 0.1);
  overflow: hidden; /* 防止内容溢出 */
}

.food-container {
  display: flex;
  height: 100%;
}

.image-section {
  flex: 1;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.food-image {
  width: 100%;
  height: 100%;
  object-fit: contain; /* 保持比例，不超出容器 */
  max-height: 400px; /* 限制最大高度 */
}

.info-section {
  width: 300px;
  padding: 30px;
  background: #f8f9fa;
  border-left: 1px solid #e9ecef;
}

.loading {
  text-align: center;
  padding: 50px;
  font-size: 18px;
  color: #666;
}
</style>