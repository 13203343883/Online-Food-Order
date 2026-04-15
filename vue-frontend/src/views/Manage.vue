<template>
  <div class="manage-container">
    <!-- 页面标题和操作栏 -->
    <div class="page-header">
      <h1>菜品管理</h1>
      <div class="operation-bar">
        <el-button type="primary" @click="handleAdd">新增菜品</el-button>
        <el-button type="success" @click="refreshData">刷新数据</el-button>
        <span class="stat-info">共 {{ FoodList.length }} 个菜品</span>
      </div>
    </div>

    <!-- 搜索框 -->
    <div class="search-bar">
      <el-input
          v-model="searchKeyword"
          placeholder="搜索菜品名称..."
          style="width: 300px"
          clearable
          @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 菜品表格 -->
    <el-table
        :data="filteredFoodList"
        stripe
        border
        style="width: 100%"
        v-loading="loading"
        :default-sort="{ prop: 'foodid', order: 'ascending' }"
    >
      <!-- 菜品ID -->
      <el-table-column prop="foodid" label="ID" width="80" sortable>
        <template #default="{ row }">
          <span style="font-weight: bold; color: #409EFF;">{{ row.foodid }}</span>
        </template>
      </el-table-column>

      <!-- 菜品名称 -->
      <el-table-column prop="Foodname" label="菜品名称" width="200">
        <template #default="{ row }">
          <div class="food-name">
            <span class="name">{{ row.Foodname }}</span>
          </div>
        </template>
      </el-table-column>

      <!-- 菜品图片 -->
      <el-table-column prop="PNG" label="图片" width="120">
        <template #default="{ row }">
          <div class="food-image">
            <el-image
                v-if="row.PNG"
                :src="row.PNG"
                :preview-src-list="[row.PNG]"
                fit="cover"
                style="width: 60px; height: 60px; border-radius: 4px;"
            />
            <div v-else class="no-image">暂无图片</div>
          </div>
        </template>
      </el-table-column>

      <!-- 菜品描述 -->
      <el-table-column prop="Description" label="描述" min-width="250">
        <template #default="{ row }">
          <div class="food-description">
            {{ row.Description || '暂无描述' }}
          </div>
        </template>
      </el-table-column>

      <!-- 价格 -->
      <el-table-column prop="price" label="价格" width="120" sortable>
        <template #default="{ row }">
          <span class="price">¥{{ row.price }}</span>
        </template>
      </el-table-column>

      <!-- 操作 -->
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button-group>
            <el-button
                type="primary"
                size="small"
                @click="handleEdit(row)"
                icon="Edit"
            >
              编辑
            </el-button>
            <el-button
                type="danger"
                size="small"
                @click="handleDelete(row.foodid)"
                icon="Delete"
            >
              删除
            </el-button>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="500px"
        @close="handleDialogClose"
    >
      <el-form
          ref="formRef"
          :model="formData"
          :rules="formRules"
          label-width="80px"
          class="food-form"
      >
        <el-form-item label="菜品名称" prop="Foodname">
          <el-input
              v-model="formData.Foodname"
              placeholder="请输入菜品名称"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number
              v-model="formData.price"
              :min="0"
              :step="1"
              controls-position="right"
              style="width: 100%"
              placeholder="请输入价格"
          />
        </el-form-item>

        <el-form-item label="描述" prop="Description">
          <el-input
              v-model="formData.Description"
              type="textarea"
              :rows="3"
              placeholder="请输入菜品描述"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="图片URL" prop="PNG">
          <el-input
              v-model="formData.PNG"
              placeholder="请输入图片URL"
              style="width: 100%"
          />
          <div class="image-preview" v-if="formData.PNG">
            <el-image
                :src="formData.PNG"
                style="width: 100px; height: 100px; margin-top: 10px;"
                fit="cover"
            />
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 删除确认对话框 -->
    <el-dialog
        v-model="deleteDialogVisible"
        title="确认删除"
        width="400px"
    >
      <span>确定要删除菜品 "{{ currentFoodName }}" 吗？此操作不可撤销。</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDelete" :loading="deleting">
            确定删除
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, nextTick } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Edit, Delete } from '@element-plus/icons-vue';
import { foodApi } from "@/api/foodApi.js";

// 数据
const FoodList = ref([]);
const loading = ref(false);
const searchKeyword = ref('');

// 对话框相关
const dialogVisible = ref(false);
const deleteDialogVisible = ref(false);
const dialogTitle = ref('');
const submitting = ref(false);
const deleting = ref(false);
const formRef = ref();
const currentFoodId = ref(null);
const currentFoodName = ref('');

// 表单数据（根据你的Food类）
const formData = ref({
  Foodname: '',
  price: 0,
  Description: '',
  PNG: ''
});

// 表单验证规则
const formRules = {
  Foodname: [
    { required: true, message: '请输入菜品名称', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '价格不能为负数', trigger: 'blur' }
  ]
};

// 计算属性：筛选后的菜品列表
const filteredFoodList = computed(() => {
  let list = FoodList.value;

  // 关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase();
    list = list.filter(item =>
        (item.Foodname && item.Foodname.toLowerCase().includes(keyword)) ||
        (item.Description && item.Description.toLowerCase().includes(keyword))
    );
  }

  return list;
});

// 监听FoodList长度变化
watch(
    () => FoodList.value.length,
    (newLength, oldLength) => {
      console.log(`菜品数量变化: ${oldLength} -> ${newLength}`);
      if (newLength !== oldLength && oldLength > 0) {
        ElMessage.success('数据已更新');
      }
    }
);

// 加载数据
const loadData = async () => {
  loading.value = true;
  try {
    const data = await foodApi.getFoodList();

    // 确保数据结构正确
    FoodList.value = data.map(item => {
      // 如果后端返回的是驼峰命名，转换为你的Food类字段名
      return {
        foodid: item.foodid || item.foodId || item.id || 0,
        Foodname: item.Foodname || item.foodName || item.name || '',
        price: item.price || 0,
        PNG: item.PNG || item.png || item.image || '',
        Description: item.Description || item.description || ''
      };
    });

    console.log('加载菜品数据:', FoodList.value);
    console.log('第一个菜品:', FoodList.value[0]);

  } catch (error) {
    console.error('加载菜品数据失败:', error);
    ElMessage.error('加载数据失败');
    FoodList.value = [];
  } finally {
    loading.value = false;
  }
};

// 刷新数据
const refreshData = () => {
  loadData();
};

// 搜索处理
const handleSearch = () => {
  // 搜索时不需要分页，直接过滤即可
};

// 添加菜品
const handleAdd = () => {
  dialogTitle.value = '新增菜品';
  formData.value = {
    Foodname: '',
    price: 0,
    Description: '',
    PNG: ''
  };
  currentFoodId.value = null;
  dialogVisible.value = true;

  nextTick(() => {
    if (formRef.value) {
      formRef.value.clearValidate();
    }
  });
};

// 编辑菜品
const handleEdit = (row) => {
  dialogTitle.value = '编辑菜品';
  currentFoodId.value = row.foodid;
  currentFoodName.value = row.Foodname;

  // 复制数据到表单
  formData.value = {
    Foodname: row.Foodname || '',
    price: row.price || 0,
    Description: row.Description || '',
    PNG: row.PNG || ''
  };

  dialogVisible.value = true;

  nextTick(() => {
    if (formRef.value) {
      formRef.value.clearValidate();
    }
  });
};

// 删除菜品
const handleDelete = (id) => {
  const food = FoodList.value.find(item => item.foodid === id);
  if (!food) return;

  currentFoodId.value = id;
  currentFoodName.value = food.Foodname;
  deleteDialogVisible.value = true;
};

// 确认删除
const confirmDelete = async () => {
  deleting.value = true;
  try {
    // 调用删除API
    await foodApi.deleteFood(currentFoodId.value);

    // 从本地列表中移除
    const index = FoodList.value.findIndex(item => item.foodid === currentFoodId.value);
    if (index !== -1) {
      FoodList.value.splice(index, 1);
    }

    ElMessage.success('删除成功');
    deleteDialogVisible.value = false;
  } catch (error) {
    console.error('删除失败:', error);
    ElMessage.error('删除失败');
  } finally {
    deleting.value = false;
  }
};

// 表单提交
const handleSubmit = async () => {
  if (!formRef.value) return;

  const valid = await formRef.value.validate();
  if (!valid) return;

  submitting.value = true;
  try {
    // 准备提交数据
    const submitData = {
      Foodname: formData.value.Foodname,
      price: formData.value.price,
      Description: formData.value.Description,
      PNG: formData.value.PNG
    };

    console.log('提交的数据:', submitData);

    if (currentFoodId.value) {

      const updateData = {
        ...submitData,
        foodid: currentFoodId.value  // 确保包含foodid
      };
      await foodApi.updateFood(updateData); // 只传一个对象

      // 更新菜品
      await foodApi.updateFood(updateData);
      ElMessage.success('更新成功');

      // 更新本地数据
      const index = FoodList.value.findIndex(item => item.foodid === currentFoodId.value);
      if (index !== -1) {
        FoodList.value[index] = { ...FoodList.value[index], ...updateData };
      }
    } else {
      // 新增菜品
      const newFood = await foodApi.addFood(submitData);
      ElMessage.success('添加成功');

      // 添加到本地列表
      FoodList.value.unshift(newFood);
    }

    dialogVisible.value = false;
  } catch (error) {
    console.error('保存失败:', error);
    ElMessage.error('保存失败: ' + (error.message || '未知错误'));
  } finally {
    submitting.value = false;
  }
};

// 对话框关闭
const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.clearValidate();
  }
};

// 初始化
onMounted(() => {
  loadData();
});
</script>

<style scoped>
.manage-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.page-header h1 {
  margin: 0;
  color: #303133;
  font-size: 24px;
}

.operation-bar {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stat-info {
  margin-left: 20px;
  color: #606266;
  font-size: 14px;
}

.search-bar {
  margin-bottom: 20px;
}

.food-name {
  display: flex;
  align-items: center;
  gap: 5px;
}

.food-name .name {
  font-weight: 500;
}

.food-image .no-image {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  border-radius: 4px;
  color: #999;
  font-size: 12px;
}

.food-description {
  color: #606266;
  font-size: 14px;
  line-height: 1.4;
}

.price {
  color: #e6a23c;
  font-weight: bold;
  font-size: 16px;
}

.food-form {
  padding-right: 20px;
}

.image-preview {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}

.el-table {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
}

.el-table :deep(.cell) {
  padding: 8px 12px;
}
</style>