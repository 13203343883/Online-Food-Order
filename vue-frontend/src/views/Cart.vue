<template>
  <div class="cart-page">
    <el-card title="我的购物车" shadow="hover">
      <!-- 加购表单组件 -->


      <!-- 购物车列表 -->
      <div v-if="cartList.length > 0">
        <el-table :data="cartList" border>
          <!-- 菜品ID列 -->
          <el-table-column prop="foodId" label="菜品ID" />
          <!-- 菜品名称列 -->
          <el-table-column prop="foodName" label="菜品名称" />
          <!-- 规格列（对应 description） -->
          <el-table-column prop="description" label="描述" />
          <!-- 单价列 -->
          <el-table-column label="单价">
            <template #default="scope">
              ¥{{ scope.row.price }}
            </template>
          </el-table-column>
          <!-- 数量列（自定义操作：加减数量） -->
          <el-table-column label="数量">
            <template #default="scope">
              <el-input-number
                  v-model="scope.row.quantity"
                  :min="1"
                  @change="handleUpdateQuantity(scope.row.foodId, scope.row.quantity)"
                  :disabled="loading || payLoading"
              />
            </template>
          </el-table-column>
          <!-- 小计列 -->
          <el-table-column label="小计">
            <template #default="scope">
              ¥{{ scope.row.subtotal }}
            </template>
          </el-table-column>
          <!-- 操作列（删除按钮） -->
          <el-table-column label="操作">
            <template #default="scope">
              <el-button
                  type="text"
                  danger
                  @click="handleDeleteFood(scope.row.foodId, scope.row.description)"
                  :loading="loading || payLoading"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 合计区域 -->
        <div class="cart-total">
          <span>商品总数：{{ totalCount }} 件</span>
          <span class="total-price">总价：¥{{ totalPrice }}</span>
          <el-button
              type="danger"
              @click="handleClearCart"
              :loading="loading || payLoading"
              style="margin-left: 20px"
          >
            清空购物车
          </el-button>
          <el-button
              type="primary"
              @click="openPayDialog"
              :loading="payLoading"
              style="margin-left: 15px"
          >
            去支付
          </el-button>
        </div>
      </div>

      <!-- 空购物车提示 -->
      <el-empty
          v-else
          description="购物车空空如也，快去加购吧！"
          class="empty-cart"
      />
    </el-card>

    <!-- 支付弹窗 -->
    <el-dialog
        v-model="payDialogVisible"
        title="选择支付方式"
        width="400px"
        :close-on-click-modal="!payLoading"
        :close-on-press-escape="!payLoading"
        :before-close="handleClosePayDialog"
    >
      <div class="pay-container">
        <div class="pay-amount">
          <span>需支付金额：</span>
          <span class="amount">¥{{ totalPrice }}</span>
        </div>

        <div class="pay-methods">
          <el-radio-group v-model="selectedPayMethod" :disabled="payLoading">
            <el-radio label="alipay">
              <div class="pay-method-item">
                <i class="el-icon-money"></i>
                <span>支付宝支付</span>
              </div>
            </el-radio>
            <el-radio label="wechat">
              <div class="pay-method-item">
                <i class="el-icon-chat-dot-round"></i>
                <span>微信支付</span>
              </div>
            </el-radio>
          </el-radio-group>
        </div>

        <div class="pay-tips">
          <i class="el-icon-info"></i>
          <span>温馨提示：此为模拟支付环境，不会产生真实交易</span>
        </div>
      </div>

      <template #footer>
        <el-button
            @click="payDialogVisible = false"
            :disabled="payLoading"
        >
          取消
        </el-button>
        <el-button
            type="primary"
            @click="handlePay"
            :loading="payLoading"
        >
          确认支付
        </el-button>
      </template>
    </el-dialog>

    <!-- 支付成功弹窗 -->
    <el-dialog
        v-model="paySuccessVisible"
        title="支付结果"
        width="350px"
        :show-close="false"
    >
      <div class="pay-result">
        <i class="el-icon-success success-icon"></i>
        <h3>支付成功！</h3>
      </div>
      <template #footer>
        <el-button type="primary" @click="handlePaySuccessConfirm">
          完成
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useCartStore } from '@/stores/cartStore'
import { storeToRefs } from 'pinia'
import { ElMessage } from 'element-plus'
import AddCartForm from '@/components/AddCartForm.vue'

// 获取购物车状态
const cartStore = useCartStore()
// 解构响应式数据（storeToRefs保持响应式）
const { cartList, totalPrice, totalCount, loading } = storeToRefs(cartStore)

// 支付相关状态
const payDialogVisible = ref(false)
const paySuccessVisible = ref(false)
const payLoading = ref(false)
const selectedPayMethod = ref('alipay') // 默认选择支付宝


// 页面加载时获取购物车列表
onMounted(() => {
  cartStore.getCartList()
})

// 加购
const handleAddCart = (formData) => {
  cartStore.addCart(
      formData.foodId,
      formData.foodName,
      formData.description,
      formData.price,
      formData.quantity
  )
}

// 修改数量
const handleUpdateQuantity = (foodId, quantity) => {
  cartStore.updateQuantity(foodId, quantity)
}

// 删除菜品
const handleDeleteFood = (foodId) => {
  cartStore.deleteFood(foodId)
}

// 清空购物车
const handleClearCart = () => {
  cartStore.clearCart()
}

// 打开支付弹窗
const openPayDialog = () => {
  if (totalPrice.value <= 0) {
    ElMessage.warning('支付金额不能为0')
    return
  }
  payDialogVisible.value = true
}

// 关闭支付弹窗前的校验
const handleClosePayDialog = (done) => {
  if (payLoading.value) {
    ElMessage.warning('支付处理中，请稍候')
    return
  }
  done()
}

// 处理支付逻辑
const handlePay = async () => {
  if (!selectedPayMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  if (totalPrice.value <= 0) {
    ElMessage.warning('支付金额不能为0')
    return
  }

  try {
    payLoading.value = true


    // === 修改从这里开始 ===
    if (selectedPayMethod.value === 'alipay') {
      // 1. 调用后端支付宝支付接口
      const response = await fetch('http://localhost:8080/pay/alipay/create', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: new URLSearchParams({
          orderNo: 'FOOD_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9),
          amount: Number(totalPrice.value).toFixed(2),
          subject: '食品订单支付 - ' + cartList.value.length + '件商品'
        })
      })

      if (!response.ok) {
        throw new Error('支付请求失败')
      }

      // 2. 获取支付宝支付表单HTML
      const formHtml = await response.text()

      console.log(formHtml.substring(0, 200))

      console.log(document.forms.length)


      // 3. 创建隐藏表单并自动提交
      const div = document.createElement('div')
      div.innerHTML = formHtml
      document.body.appendChild(div)

      setTimeout(() => {
        if (document.forms.length > 0) {
          document.forms[0].submit()
        } else {
          console.error('表单未成功添加')
        }
      }, 50)

      // 4. 清空购物车（支付跳转前）
      cartStore.clearCart()

      // 5. 自动提交表单，跳转到支付宝支付页面
      setTimeout(() => {
        document.forms[0].submit()
      }, 100)

    } else {
      // 微信支付（暂时保留模拟）
      console.log('微信支付待实现')
      await new Promise(resolve => setTimeout(resolve, 1500))
      cartStore.clearCart()
      payDialogVisible.value = false
      paySuccessVisible.value = true
    }
    // === 修改到此结束 ===


    ElMessage.success('支付请求处理成功')
  } catch (error) {
    ElMessage.error('支付失败，请重试')
    console.error('支付失败：', error)
  } finally {
    payLoading.value = false
  }
}

// 支付成功确认
const handlePaySuccessConfirm = () => {
  paySuccessVisible.value = false
  ElMessage.info('订单已完成，感谢您的购买')
}
</script>

<style scoped>
.cart-page {
  width: 90%;
  margin: 50px auto;
}
.cart-total {
  margin-top: 20px;
  text-align: right;
  font-size: 16px;
  font-weight: bold;
}
.total-price {
  margin-left: 20px;
  color: #e64340;
}
.empty-cart {
  margin: 50px 0;
}

/* 支付弹窗样式 */
.pay-container {
  padding: 10px 0;
}
.pay-amount {
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}
.pay-amount .amount {
  color: #e64340;
  font-weight: bold;
  font-size: 20px;
}
.pay-methods {
  margin: 20px 0;
}
.pay-method-item {
  display: flex;
  align-items: center;
  padding: 10px;
  border-radius: 6px;
  transition: all 0.3s;
}
.pay-method-item:hover {
  background-color: #f5f7fa;
}
.pay-method-item i {
  font-size: 24px;
  margin-right: 10px;
}
.pay-method-item i.el-icon-money {
  color: #1677ff;
}
.pay-method-item i.el-icon-chat-dot-round {
  color: #07c160;
}
.pay-method-item span {
  font-size: 16px;
}
.pay-tips {
  margin-top: 20px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 6px;
  color: #666;
  font-size: 14px;
}
.pay-tips i {
  margin-right: 5px;
  color: #1677ff;
}

/* 支付结果样式 */
.pay-result {
  text-align: center;
  padding: 20px 0;
}
.success-icon {
  font-size: 60px;
  color: #67c23a;
  margin-bottom: 15px;
}
.pay-result h3 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}
.pay-result p {
  font-size: 16px;
  color: #666;
  margin: 5px 0;
}

/* 防止按钮重复点击的样式 */
:deep(.el-button--loading) {
  pointer-events: none;
}
</style>