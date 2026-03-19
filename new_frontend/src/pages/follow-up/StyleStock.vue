<template>
  <div class="style-stock-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>款式和库存管理</span>
        </div>
      </template>
    </el-card>

    <!-- 标签页 -->
    <el-card class="content-card">
      <el-tabs v-model="activeTab">
        <!-- 款式管理 -->
        <el-tab-pane label="款式管理" name="style">
          <!-- 搜索条件 -->
          <el-form :model="styleSearchForm" label-width="100px" class="search-form">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="款式名称">
                  <el-input v-model="styleSearchForm.styleName" placeholder="请输入款式名称" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="款式编码">
                  <el-input v-model="styleSearchForm.styleCode" placeholder="请输入款式编码" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="操作">
                  <el-button @click="resetStyleForm">重置</el-button>
                  <el-button type="primary" @click="handleStyleSearch">搜索</el-button>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>

          <!-- 款式列表 -->
          <div class="list-container">
            <el-button type="primary" @click="handleAddStyle" style="margin-bottom: 10px;">
              <el-icon><Plus /></el-icon>
              新增款式
            </el-button>
            <el-table :data="styleList" style="width: 100%">
              <el-table-column prop="styleId" label="款式ID" width="100" />
              <el-table-column prop="styleName" label="款式名称" min-width="150" />
              <el-table-column prop="styleCode" label="款式编码" min-width="150" />
              <el-table-column prop="basePrice" label="基准报价" width="120" />
              <el-table-column prop="description" label="描述" min-width="200" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button size="small" @click="handleUpdateStyle(scope.row)">
                    编辑
                  </el-button>
                  <el-button size="small" type="danger" @click="handleDeleteStyle(scope.row.styleId)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="stylePagination.currentPage"
                v-model:page-size="stylePagination.pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="stylePagination.total"
                @size-change="handleStyleSizeChange"
                @current-change="handleStyleCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 库存管理 -->
        <el-tab-pane label="库存管理" name="stock">
          <!-- 搜索条件 -->
          <el-form :model="stockSearchForm" label-width="100px" class="search-form">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-form-item label="款式ID">
                  <el-input v-model="stockSearchForm.styleId" type="number" placeholder="请输入款式ID" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="尺码">
                  <el-input v-model="stockSearchForm.sizeSpec" placeholder="请输入尺码" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="颜色">
                  <el-input v-model="stockSearchForm.colorSpec" placeholder="请输入颜色" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="预警库存">
                  <el-switch v-model="stockSearchForm.lowStock" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="24" class="text-right">
                <el-button @click="resetStockForm">重置</el-button>
                <el-button type="primary" @click="handleStockSearch">搜索</el-button>
              </el-col>
            </el-row>
          </el-form>

          <!-- 库存列表 -->
          <div class="list-container">
            <el-button type="primary" @click="handleAddStock" style="margin-bottom: 10px;">
              <el-icon><Plus /></el-icon>
              新增/更新库存
            </el-button>
            <el-table :data="stockList" style="width: 100%">
              <el-table-column prop="stockId" label="库存ID" width="100" />
              <el-table-column prop="styleId" label="款式ID" width="100" />
              <el-table-column prop="sizeSpec" label="尺码" width="100" />
              <el-table-column prop="colorSpec" label="颜色" width="100" />
              <el-table-column prop="quantity" label="数量" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.quantity <= scope.row.warningThreshold ? 'danger' : null">
                    {{ scope.row.quantity }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="warningThreshold" label="预警阈值" width="120" />
              <el-table-column prop="warehouseLocation" label="仓库位置" min-width="150" />
              <el-table-column prop="lastInTime" label="最后入库时间" width="180" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button size="small" @click="handleUpdateStock(scope.row)">
                    编辑
                  </el-button>
                  <el-button size="small" type="danger" @click="handleDeleteStock(scope.row.stockId)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="stockPagination.currentPage"
                v-model:page-size="stockPagination.pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="stockPagination.total"
                @size-change="handleStockSizeChange"
                @current-change="handleStockCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 新增/编辑款式对话框 -->
    <el-dialog
      v-model="styleDialogVisible"
      :title="isEditingStyle ? '编辑款式' : '新增款式'"
      width="50%"
    >
      <el-form :model="styleForm" :rules="styleRules" ref="styleFormRef" label-width="120px">
        <el-form-item label="款式名称" prop="styleName">
          <el-input v-model="styleForm.styleName" placeholder="请输入款式名称" />
        </el-form-item>
        <el-form-item label="款式编码" prop="styleCode">
          <el-input v-model="styleForm.styleCode" placeholder="请输入款式编码" />
        </el-form-item>
        <el-form-item label="基准报价" prop="basePrice">
          <el-input v-model="styleForm.basePrice" type="number" placeholder="请输入基准报价" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="styleForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="styleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveStyle">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 新增/编辑库存对话框 -->
    <el-dialog
      v-model="stockDialogVisible"
      :title="isEditingStock ? '编辑库存' : '新增/更新库存'"
      width="50%"
    >
      <el-form :model="stockForm" :rules="stockRules" ref="stockFormRef" label-width="120px">
        <el-form-item label="款式ID" prop="styleId">
          <el-input v-model="stockForm.styleId" type="number" placeholder="请输入款式ID" />
        </el-form-item>
        <el-form-item label="尺码" prop="sizeSpec">
          <el-input v-model="stockForm.sizeSpec" placeholder="请输入尺码" />
        </el-form-item>
        <el-form-item label="颜色" prop="colorSpec">
          <el-input v-model="stockForm.colorSpec" placeholder="请输入颜色" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="stockForm.quantity" type="number" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input v-model="stockForm.warningThreshold" type="number" placeholder="请输入预警阈值" />
        </el-form-item>
        <el-form-item label="仓库位置">
          <el-input v-model="stockForm.warehouseLocation" placeholder="请输入仓库位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="stockDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveStock">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import service from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// 激活的标签页
const activeTab = ref('style')

// 款式管理
const styleSearchForm = reactive({
  styleName: '',
  styleCode: ''
})

const styleList = ref([])

const stylePagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const styleDialogVisible = ref(false)
const isEditingStyle = ref(false)

const styleForm = reactive({
  styleId: '',
  styleName: '',
  styleCode: '',
  basePrice: '',
  description: ''
})

const styleRules = {
  styleName: [{ required: true, message: '请输入款式名称', trigger: 'blur' }],
  styleCode: [{ required: true, message: '请输入款式编码', trigger: 'blur' }],
  basePrice: [{ required: true, message: '请输入基准报价', trigger: 'blur' }]
}

const styleFormRef = ref(null)

// 库存管理
const stockSearchForm = reactive({
  styleId: '',
  sizeSpec: '',
  colorSpec: '',
  lowStock: false
})

const stockList = ref([])

const stockPagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const stockDialogVisible = ref(false)
const isEditingStock = ref(false)

const stockForm = reactive({
  id: '',
  styleId: '',
  sizeSpec: '',
  colorSpec: '',
  quantity: '',
  warningThreshold: 10,
  warehouseLocation: ''
})

const stockRules = {
  styleId: [{ required: true, message: '请输入款式ID', trigger: 'blur' }],
  sizeSpec: [{ required: true, message: '请输入尺码', trigger: 'blur' }],
  colorSpec: [{ required: true, message: '请输入颜色', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const stockFormRef = ref(null)

// 款式管理方法
const resetStyleForm = () => {
  styleSearchForm.styleName = ''
  styleSearchForm.styleCode = ''
}

const handleStyleSearch = () => {
  stylePagination.currentPage = 1
  getStyleList()
}

const handleStyleSizeChange = (size) => {
  stylePagination.pageSize = size
  getStyleList()
}

const handleStyleCurrentChange = (current) => {
  stylePagination.currentPage = current
  getStyleList()
}

const getStyleList = async () => {
  try {
    const params = {
      pageNum: stylePagination.currentPage,
      pageSize: stylePagination.pageSize
    }
    
    if (styleSearchForm.styleName) {
      params.styleName = styleSearchForm.styleName
    }
    if (styleSearchForm.styleCode) {
      params.styleCode = styleSearchForm.styleCode
    }
    
    const response = await service.post('/prod/style/list', params)
    
    if (response.code === 200) {
      styleList.value = response.data.rows
      stylePagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取款式列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

const handleAddStyle = () => {
  isEditingStyle.value = false
  Object.assign(styleForm, {
    styleId: '',
    styleName: '',
    styleCode: '',
    basePrice: '',
    description: ''
  })
  styleDialogVisible.value = true
}

const handleUpdateStyle = (row) => {
  isEditingStyle.value = true
  Object.assign(styleForm, row)
  styleDialogVisible.value = true
}

const handleSaveStyle = async () => {
  if (!styleFormRef.value) return
  
  try {
    await styleFormRef.value.validate()
    
    // 准备发送的参数
    const formData = { ...styleForm }
    
    // 移除空值
    Object.keys(formData).forEach(key => {
      if (formData[key] === '' || formData[key] === null || formData[key] === undefined) {
        delete formData[key]
      }
    })
    
    let response
    if (isEditingStyle.value) {
      response = await service.put('/prod/style/update', formData)
    } else {
      response = await service.post('/prod/style/add', formData)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEditingStyle.value ? '更新成功' : '创建成功')
      styleDialogVisible.value = false
      getStyleList()
    } else {
      ElMessage.error(response.msg || (isEditingStyle.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

const handleDeleteStyle = async (styleId) => {
  if (!styleId || styleId === '' || styleId === 'undefined') {
    ElMessage.error('无效的款式ID')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除这个款式吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await service.delete(`/prod/style/delete/${styleId}`)
    
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getStyleList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 库存管理方法
const resetStockForm = () => {
  stockSearchForm.styleId = ''
  stockSearchForm.sizeSpec = ''
  stockSearchForm.colorSpec = ''
  stockSearchForm.lowStock = false
}

const handleStockSearch = () => {
  stockPagination.currentPage = 1
  getStockList()
}

const handleStockSizeChange = (size) => {
  stockPagination.pageSize = size
  getStockList()
}

const handleStockCurrentChange = (current) => {
  stockPagination.currentPage = current
  getStockList()
}

const getStockList = async () => {
  try {
    const params = {
      pageNum: stockPagination.currentPage,
      pageSize: stockPagination.pageSize
    }
    
    if (stockSearchForm.styleId) {
      params.styleId = stockSearchForm.styleId
    }
    if (stockSearchForm.sizeSpec) {
      params.sizeSpec = stockSearchForm.sizeSpec
    }
    if (stockSearchForm.colorSpec) {
      params.colorSpec = stockSearchForm.colorSpec
    }
    if (stockSearchForm.lowStock) {
      params.lowStock = stockSearchForm.lowStock
    }
    
    const response = await service.post('/prod/stock/list', params)
    
    if (response.code === 200) {
      stockList.value = response.data.rows
      stockPagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取库存列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

const handleAddStock = () => {
  isEditingStock.value = false
  Object.assign(stockForm, {
    id: '',
    styleId: '',
    sizeSpec: '',
    colorSpec: '',
    quantity: '',
    warningThreshold: 10,
    warehouseLocation: ''
  })
  stockDialogVisible.value = true
}

const handleUpdateStock = (row) => {
  isEditingStock.value = true
  // 转换字段名，确保与表单模型匹配
  const formData = {
    id: row.stockId,
    styleId: row.styleId,
    sizeSpec: row.sizeSpec,
    colorSpec: row.colorSpec,
    quantity: row.quantity,
    warningThreshold: row.warningThreshold,
    warehouseLocation: row.warehouseLocation
  }
  Object.assign(stockForm, formData)
  stockDialogVisible.value = true
}

const handleSaveStock = async () => {
  if (!stockFormRef.value) return
  
  try {
    await stockFormRef.value.validate()
    
    // 准备发送的参数
    const formData = { ...stockForm }
    
    // 移除空值
    Object.keys(formData).forEach(key => {
      if (formData[key] === '' || formData[key] === null || formData[key] === undefined) {
        delete formData[key]
      }
    })
    
    const response = await service.post('/prod/stock/upsert', formData)
    
    if (response.code === 200) {
      ElMessage.success('保存成功')
      stockDialogVisible.value = false
      getStockList()
    } else {
      ElMessage.error(response.msg || '保存失败')
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

const handleDeleteStock = async (id) => {
  if (!id || id === '' || id === 'undefined') {
    ElMessage.error('无效的库存ID')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除这个库存记录吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await service.delete(`/prod/stock/delete/${id}`)
    
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getStockList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 初始化
onMounted(() => {
  getStyleList()
  getStockList()
})
</script>

<style scoped>
.style-stock-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.content-card {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.list-container {
  margin-top: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  text-align: right;
}

.text-right {
  text-align: right;
}
</style>