<<template>
  <div class="add-cart-form">
    <!-- 新增：预设菜品下拉选择（快速填充） -->
    <el-select
      v-model="selectedTestFood"
      placeholder="选择测试菜品"
      style="width: 200px;"
      @change="fillTestFood"
    >
      <el-option label="请选择" value="" />
      <el-option label="麻辣小龙虾（微辣）" value="lobster" />
      <el-option label="可口可乐（500ml）" value="coke" />
      <el-option label="白米饭（小碗）" value="rice" />
      <el-option label="香辣鸡翅（6个）" value="wings" />
    </el-select>

    <!-- 原有表单输入框 -->
    <el-input
      v-model="form.foodId"
      placeholder="菜品ID"
      style="width: 100px;"
    />
    <el-input
      v-model="form.foodName"
      placeholder="菜品名称"
      style="width: 200px;"
    />
    <el-input
      v-model="form.description"
      placeholder="描述"
      type="text"
      style="width: 200px;"
    />
    <el-input
      v-model="form.price"
      type="number"
      placeholder="单价"
      style="width: 100px;"
    />
    <el-input-number
      v-model="form.quantity"
      min="1"
      style="width: 100px;"
    />

    <!-- 新增：清空表单按钮 -->
    <el-button
      @click="resetForm"
      style="width: 80px;"
    >
      清空
    </el-button>
    <el-button
      type="primary"
      @click="handleAddCart"
      :loading="loading"
      style="width: 80px;"
    >
      加购
    </el-button>

    <!-- 可选：历史菜品记录（本地缓存） -->
    <div class="history-food" style="margin-top: 10px; width: 100%;">
      <span style="color: #666; font-size: 12px;">历史加购菜品：</span>
      <el-tag
        v-for="(item, index) in historyFoodList"
        :key="index"
        closable
        @click="fillHistoryFood(item)"
        @close="removeHistoryFood(index)"
        style="margin: 0 5px;"
      >
        {{ item.foodName }}（{{ item.foodId }}）
      </el-tag>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { defineEmits } from 'vue'
import { ElMessage } from 'element-plus'

// 定义事件
const emit = defineEmits(['addCart'])

// 1. 预设测试菜品库（核心：多菜品测试数据）
const testFoodLib = {
  lobster: { // 麻辣小龙虾
    foodId: '101',
    foodName: '麻辣小龙虾',
    description: '微辣，500g装',
    price: 98,
    quantity: 1
  },
  coke: { // 可口可乐
    foodId: '201',
    foodName: '可口可乐',
    description: '500ml/瓶',
    price: 3,
    quantity: 2
  },
  rice: { // 白米饭
    foodId: '301',
    foodName: '白米饭',
    description: '小碗',
    price: 2,
    quantity: 1
  },
  wings: { // 香辣鸡翅
    foodId: '401',
    foodName: '香辣鸡翅',
    description: '6个/份',
    price: 28,
    quantity: 1
  }
}

// 2. 响应式数据
const selectedTestFood = ref('') // 选中的预设菜品
const form = reactive({
  foodId: '101',
  foodName: '麻辣小龙虾',
  description: '微辣，500g装',
  price: 98,
  quantity: 1
})
const loading = ref(false)

// 3. 本地缓存历史菜品（可选，方便重复测试）
const historyFoodList = ref(JSON.parse(localStorage.getItem('cartTestHistory') || '[]'))

// 4. 填充预设测试菜品到表单
const fillTestFood = (value) => {
  if (!value) return
  const food = testFoodLib[value]
  Object.assign(form, food) // 一键填充表单
}

// 5. 清空表单
const resetForm = () => {
  Object.assign(form, {
    foodId: '',
    foodName: '',
    description: '',
    price: '',
    quantity: 1
  })
  selectedTestFood.value = '' // 清空下拉选择
}

// 6. 填充历史菜品到表单（可选）
const fillHistoryFood = (item) => {
  Object.assign(form, item)
}

// 7. 删除历史菜品（可选）
const removeHistoryFood = (index) => {
  historyFoodList.value.splice(index, 1)
  localStorage.setItem('cartTestHistory', JSON.stringify(historyFoodList.value))
}

// 8. 加购逻辑（强化校验 + 记录历史）
const handleAddCart = () => {
  // 强校验：确保参数合法
  if (!form.foodId?.trim()) {
    ElMessage.warning('菜品ID不能为空！')
    return
  }
  if (!form.foodName?.trim()) {
    ElMessage.warning('菜品名称不能为空！')
    return
  }
  if (!form.price || form.price <= 0) {
    ElMessage.warning('单价必须大于0！')
    return
  }
  if (!form.quantity || form.quantity < 1) {
    ElMessage.warning('数量必须大于0！')
    return
  }

  loading.value = true

  // 格式化参数（统一类型）
  const cartData = {
    foodId: form.foodId.trim(),
    foodName: form.foodName.trim(),
    description: form.description.trim() || '无描述', // 描述可选，兜底
    price: Number(form.price),
    quantity: Number(form.quantity)
  }

  // 触发父组件加购事件
  emit('addCart', cartData)

  // 记录到历史菜品（去重）
  const isExist = historyFoodList.value.some(item => item.foodId === cartData.foodId)
  if (!isExist) {
    historyFoodList.value.push({ ...cartData })
    localStorage.setItem('cartTestHistory', JSON.stringify(historyFoodList.value))
  }

  // 重置数量（保留其他信息，方便连续加购）
  form.quantity = 1
  loading.value = false
  ElMessage.success('加购请求已发送！')
}

// 可选：监听历史菜品变化，同步到本地缓存
watch(historyFoodList, (newVal) => {
  localStorage.setItem('cartTestHistory', JSON.stringify(newVal))
}, { deep: true })
</script>

<style scoped>
.add-cart-form {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.history-food {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}
</style>