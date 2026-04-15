
<script setup>
import {logout, getCurrentUser, getCaptcha} from '../api/user'
import {onMounted, ref, watch} from "vue";
import {foodApi} from "@/api/foodApi.js";
import router from "@/router/index.js";
import {ElMessage} from "element-plus";
import {useCartStore} from "@/stores/cartStore.js";



const cartStore = useCartStore();
const Admins=ref([]);
const user=ref();
let isAdmin = ref(false);
let userEmail = ref("");

// 这是登出的方法
const handleLogout = async () => {
  try {
    await logout()
    localStorage.removeItem('userInfo')
    localStorage.removeItem('userName')
    localStorage.removeItem('userEmail')
    ElMessage.success('退出登录成功')
    isAdmin.value = false
  cartStore.logout()
  } catch (error) {
    console.error('退出登录失败:', error)
  }
  window.location.reload()
}
const checkAdminPermission= ()=>{

  for (let Admin of Admins.value){
    if(Admin.Email===userEmail){
      isAdmin.value=true;
      console.log(Admin.Email);
      console.log(userEmail)
    }
    console.log(isAdmin);
  }
}

watch(
    // 同时监听user和Admins
    [() => user.value, () => Admins.value],
    () => {
      // 只有当两个数据都有值时才检查
      if (user.value && Admins.value.length > 0) {
        checkAdminPermission();
      }
    },
    { deep: true } // 深度监听
);

onMounted(() => {
  getCurrentUser().then(data=>{
    user.value=data;
    console.log(data)
  }).catch(error => {
    console.error('用户获取失败', error)
  })

  foodApi.getAdmins().then(data=>{
    Admins.value=data;
    console.log(Admins.value)
  })
userEmail = localStorage.getItem('userEmail');


});

</script>

<template>
  <div class="common-layout"> 
    <el-container style="height: 100vh; width: 100vw">
      
      <!-- 顶部内容 -->
      <el-header>   
        <el-menu :router="true"
    :default-active="activeIndex"
    class="el-menu-demo"
    mode="horizontal" 
    @select="handleSelect"
  >
  <!-- 菜单栏 -->
    <el-menu-item index="/home">首页</el-menu-item>
    <el-menu-item index="/cart">购物车</el-menu-item>
    <el-menu-item index="/Manage" v-if="isAdmin.valueOf()">管理</el-menu-item>
        <!-- 等个V-if ，未登录时显示为登录按钮-->
    <el-sub-menu v-if="user" index="4">
      <template #title>
        <span><el-avatar :size="50" :src="circleUrl" /></span>
      </template>
      <el-menu-item index="/login" @click="handleLogout">退出登录</el-menu-item>
    </el-sub-menu>
          <el-menu-item v-else index="/">前往登录</el-menu-item>

  </el-menu>

      </el-header>
<!-- 主体内容 -->
      <el-main class="Body" padding="0">  
        <div class="main">
          <router-view></router-view>
        </div>

      </el-main>
    </el-container>
  </div>
</template>




<style scoped>
.common-layout {
  height: auto; 
  min-height: 100vh; 
  display: flex;
  flex-direction: column;
}

.el-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.Body {
  flex: 1;
  overflow: visible; 
    background-image: url("../../public/back.jpg");
    padding:0;
}
.el-header{
    box-shadow: 0 0 20px rgba(0,0,0,0.1);
}

.el-menu{
  display: flex;
  justify-content: center;

}
</style>


<style>
html, body {
  height: auto; 
  margin: 0;
  padding: 0;
  overflow-y: auto; 
}

#app {
  min-height: 100vh;
}
</style>
