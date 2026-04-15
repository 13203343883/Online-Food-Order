import { defineStore } from 'pinia'
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { cartApi } from '@/api/cartApi'

/**
 * 购物车状态管理（对接后端接口，全局共享）
 */
export const useCartStore = defineStore('cart', {
  state: () => ({
    userName: ref(localStorage.getItem('userName') || ''), // 用户名（持久化）
    cartList: reactive([]), // 购物车列表（响应式，对接后端CartItemVO）
    loading: ref(false) // 请求加载状态
  }),
  getters: {
    // 计算总价（对接后端返回的subtotal）
    totalPrice: (state) => {
      return state.cartList.reduce((sum, item) => sum + (item.subtotal || 0), 0).toFixed(2)
    },
    // 计算商品总数
    totalCount: (state) => {
      return state.cartList.reduce((sum, item) => sum + (item.quantity || 0), 0)
    },
  },
  actions: {
    /*
     * 初始化用户名（登录时调用）
     */
    initUserName(userName) {
      this.userName = userName
      localStorage.setItem('userName', userName)
      // 登录后自动加载购物车
      this.getCartList()
      
    },

    /**
     * 加购菜品（调用后端接口）
     */
    async addCart(foodId, foodName, description, price, quantity = 1) {
      if (!this.userName) {
        ElMessage.warning('请先登录！')
        return
      }
      this.loading = true
      try {
     
        await cartApi.addCart({
          userName: this.userName,
          foodId,
          foodName,
          description,
          price,
          quantity
        })
        ElMessage.success(`成功加购${quantity}份${foodName}`)
        // 加购后刷新列表
        this.getCartList()
      } catch (error) {
        ElMessage.error('加购失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    /**
     * 查询购物车列表（调用后端接口）
     */
    async getCartList() {
      if (!this.userName) return
      this.loading = true
      try {
        const data = await cartApi.getCartList(this.userName)






        this.cartList = data || [] // 覆盖本地列表，保证和后端一致
      } catch (error) {
        ElMessage.error('获取购物车失败：' + error.message)
      } finally {
        this.loading = false
      }
      console.log("Get购物车成功")
    },

    /**
     * 修改菜品数量（调用后端接口）
     */
    async updateQuantity(foodId,quantity) {
      if (!this.userName) return
      this.loading = true
      try {
        await cartApi.updateQuantity({
          userName: this.userName,
          foodId,
          quantity
        })
        ElMessage.success('数量修改成功')
        // 刷新列表（保证和后端数据一致）
        this.getCartList()
      } catch (error) {
        ElMessage.error('修改失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    /**
     * 删除单个菜品（调用后端接口）
     */
    async deleteFood(foodId) {
      if (!this.userName) return
      this.loading = true
      try {
        await cartApi.deleteFood(this.userName, foodId)
        ElMessage.success('删除成功')
        this.getCartList()
      } catch (error) {
        ElMessage.error('删除失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    /**
     * 清空购物车（调用后端接口）
     */
    async clearCart() {
      if (!this.userName) return
      this.loading = true
      try {
        await cartApi.clearCart(this.userName)
        this.cartList = [] // 清空本地列表
        ElMessage.success('购物车已清空')
      } catch (error) {
        ElMessage.error('清空失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    /**
     * 退出登录（清空状态）
     */
    logout() {
      this.userName = ''
      this.cartList = []
      localStorage.removeItem('userName')
    }
  }
})