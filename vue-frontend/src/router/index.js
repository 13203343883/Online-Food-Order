// router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cartStore'

// 导入所有视图组件
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Home from '@/views/Home.vue'
import Cart from '@/views/Cart.vue'
import Main from '@/views/Main.vue'
import Info from '@/views/Info.vue'
import Manage from "@/views/Manage.vue";

const routes = [
    // 默认重定向
    {
        path: '/',
        redirect: '/home'
    },

    // 认证相关
    {
        path: '/login',
        name: 'Login',
        component: Login,
        meta: { guestOnly: true } // 仅未登录可访问
    },
    {
        path: '/register',
        name: 'Register',
        component: Register,
        meta: { guestOnly: true }
    },

    // 主页面相关
    {
        path: '/home',
        name: 'Home',
        component: Home,
        meta: { requiresAuth: true },
        // 添加子路由
        children: [
            {
                path: '',  // 默认子路由，访问 /home 时显示
                name: 'HomeMain',
                component: Main  // 在 Home 的 router-view 中显示 Main
            },
            {
                path: 'foods/:id',  // 注意：这里是 /home/foods/:id
                name: 'FoodInfo',
                component: Info,
                props: true
            },
            {
                path: '/cart',
                name: 'Cart',
                component: Cart,
                meta: { requiresAuth: true }
            },
            {
              path: '/Manage',
              name: 'Manage',
              component: Manage,
            }
        ]
    },


    // 购物车


    // 404 处理
    {
        path: '/:pathMatch(.*)*',
        redirect: '/home'
    }
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL || '/'),
    routes
})

// 统一路由守卫
router.beforeEach((to, from, next) => {
    // 获取用户认证状态（两种方式兼容）
    const cartStore = useCartStore()
    const hasLocalUser = localStorage.getItem('userInfo') !== null
    const hasStoreUser = cartStore.userName !== ''
    const isAuthenticated = hasLocalUser || hasStoreUser

    // 检查是否需要登录
    if (to.meta.requiresAuth && !isAuthenticated) {
        ElMessage.warning('请先登录！')
        next('/login')
        return
    }

    // 检查是否仅允许未登录访问（如登录页）
    if (to.meta.guestOnly && isAuthenticated) {
        ElMessage.warning('您已登录，请先退出')
        next('/home')
        return
    }

    next()
})

export default router