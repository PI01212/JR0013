<template>
  <div class="raw-material-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>原料管理</span>
        </div>
      </template>
    </el-card>

    <!-- 标签页 -->
    <el-tabs v-model="activeTab" class="tabs">
      <!-- 原料基础信息管理 -->
      <el-tab-pane label="原料基础信息" name="material">
        <el-card class="content-card">
          <div class="card-header">
            <el-button type="primary" @click="handleCreateMaterial">
              <el-icon><Plus /></el-icon>
              新增原料
            </el-button>
          </div>

          <!-- 搜索条件 -->
          <el-form :model="materialSearchForm" label-width="100px" class="search-form">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="原料名称">
                  <el-input v-model="materialSearchForm.materialName" placeholder="请输入原料名称" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="原料类别">
                  <el-input v-model="materialSearchForm.category" placeholder="请输入原料类别" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item>
                  <el-button @click="resetMaterialForm">重置</el-button>
                  <el-button type="primary" @click="getMaterialList">搜索</el-button>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>

          <!-- 原料列表 -->
          <el-table :data="materialList" style="width: 100%">
            <el-table-column prop="materialId" label="原料ID" width="100" />
            <el-table-column prop="materialName" label="原料名称" min-width="150" />
            <el-table-column prop="category" label="原料类别" width="120" />
            <el-table-column prop="unit" label="计量单位" width="100" />
            <el-table-column prop="specStandard" label="规格标准" min-width="150" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-button size="small" @click="handleEditMaterial(scope.row)">
                  编辑
                </el-button>
                <el-button size="small" type="danger" @click="handleDeleteMaterial(scope.row.materialId)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="materialPagination.currentPage"
              v-model:page-size="materialPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="materialPagination.total"
              @size-change="handleMaterialSizeChange"
              @current-change="handleMaterialCurrentChange"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 原料库存管理 -->
      <el-tab-pane label="原料库存" name="stock">
        <el-card class="content-card">
          <div class="card-header">
            <el-button type="primary" @click="handleCreateStock">
              <el-icon><Plus /></el-icon>
              新增库存
            </el-button>
          </div>

          <!-- 搜索条件 -->
          <el-form :model="stockSearchForm" label-width="100px" class="search-form">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-form-item label="原料ID">
                  <el-input v-model="stockSearchForm.materialId" type="number" placeholder="请输入原料ID" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="批次号">
                  <el-input v-model="stockSearchForm.batchNo" placeholder="请输入批次号" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="低库存">
                  <el-checkbox v-model="stockSearchForm.lowStock">只查低库存</el-checkbox>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item>
                  <el-button @click="resetStockForm">重置</el-button>
                  <el-button type="primary" @click="getStockList">搜索</el-button>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>

          <!-- 库存列表 -->
          <el-table :data="stockList" style="width: 100%">
            <el-table-column prop="stockId" label="库存ID" width="100" />
            <el-table-column prop="materialId" label="原料ID" width="100" />
            <el-table-column prop="batchNo" label="批次号" min-width="150" />
            <el-table-column prop="quantity" label="数量" width="100" />
            <el-table-column prop="unitPrice" label="单价" width="100" />
            <el-table-column prop="warningThreshold" label="预警阈值" width="120" />
            <el-table-column prop="storageDate" label="入库日期" width="150" />
            <el-table-column prop="supplierEnterpriseId" label="供应商ID" width="120" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button size="small" @click="handleEditStock(scope.row)">
                  编辑
                </el-button>
                <el-button size="small" type="warning" @click="handleAdjustStock(scope.row.stockId)">
                  调整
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
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增/编辑原料对话框 -->
    <el-dialog
      v-model="materialDialogVisible"
      :title="isEditingMaterial ? '编辑原料' : '新增原料'"
      width="50%"
    >
      <el-form :model="materialForm" :rules="materialRules" ref="materialFormRef" label-width="120px">
        <el-form-item label="原料名称" prop="materialName">
          <el-input v-model="materialForm.materialName" placeholder="请输入原料名称" />
        </el-form-item>
        <el-form-item label="原料类别">
          <el-input v-model="materialForm.category" placeholder="请输入原料类别" />
        </el-form-item>
        <el-form-item label="计量单位" prop="unit">
          <el-input v-model="materialForm.unit" placeholder="请输入计量单位" />
        </el-form-item>
        <el-form-item label="规格标准">
          <el-input v-model="materialForm.specStandard" placeholder="请输入规格标准" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="materialDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveMaterial">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 新增/编辑库存对话框 -->
    <el-dialog
      v-model="stockDialogVisible"
      :title="isEditingStock ? '编辑库存' : '新增库存'"
      width="50%"
    >
      <el-form :model="stockForm" :rules="stockRules" ref="stockFormRef" label-width="120px">
        <el-form-item label="原料ID" prop="materialId">
          <el-input v-model="stockForm.materialId" type="number" placeholder="请输入原料ID" />
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="stockForm.batchNo" placeholder="请输入批次号" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="stockForm.quantity" type="number" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="单价">
          <el-input v-model="stockForm.unitPrice" type="number" placeholder="请输入单价" />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input v-model="stockForm.warningThreshold" type="number" placeholder="请输入预警阈值" />
        </el-form-item>
        <el-form-item label="入库日期">
          <el-date-picker
            v-model="stockForm.storageDate"
            type="date"
            placeholder="请选择入库日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="供应商ID">
          <el-input v-model="stockForm.supplierEnterpriseId" type="number" placeholder="请输入供应商ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="stockDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveStock">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 调整库存对话框 -->
    <el-dialog
      v-model="adjustDialogVisible"
      title="调整库存"
      width="40%"
    >
      <el-form :model="adjustForm" :rules="adjustRules" ref="adjustFormRef" label-width="120px">
        <el-form-item label="调整数量" prop="changeQty">
          <el-input v-model="adjustForm.changeQty" type="number" placeholder="请输入调整数量（正数增加，负数减少）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="adjustDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveAdjust">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import service from '@/utils/request'
import { ElMessage } from 'element-plus'

// 标签页
const activeTab = ref('material')

// 原料基础信息
const materialList = ref([])
const materialPagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
const materialSearchForm = reactive({
  materialName: '',
  category: ''
})
const materialDialogVisible = ref(false)
const isEditingMaterial = ref(false)
const materialForm = reactive({
  materialId: '',
  materialName: '',
  category: '',
  unit: '',
  specStandard: ''
})
const materialRules = {
  materialName: [{ required: true, message: '请输入原料名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入计量单位', trigger: 'blur' }]
}
const materialFormRef = ref(null)

// 原料库存
const stockList = ref([])
const stockPagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
const stockSearchForm = reactive({
  materialId: '',
  batchNo: '',
  lowStock: false
})
const stockDialogVisible = ref(false)
const isEditingStock = ref(false)
const stockForm = reactive({
  stockId: '',
  materialId: '',
  batchNo: '',
  quantity: '',
  unitPrice: '',
  warningThreshold: '',
  storageDate: '',
  supplierEnterpriseId: ''
})
const stockRules = {
  materialId: [{ required: true, message: '请输入原料ID', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}
const stockFormRef = ref(null)

// 调整库存
const adjustDialogVisible = ref(false)
const adjustForm = reactive({
  changeQty: ''
})
const adjustRules = {
  changeQty: [{ required: true, message: '请输入调整数量', trigger: 'blur' }]
}
const adjustFormRef = ref(null)
const currentStockId = ref(null)

// 重置原料搜索表单
const resetMaterialForm = () => {
  materialSearchForm.materialName = ''
  materialSearchForm.category = ''
}

// 获取原料列表
const getMaterialList = async () => {
  try {
    const response = await service.post('/raw/material/list', {
      pageNum: materialPagination.currentPage,
      pageSize: materialPagination.pageSize,
      materialName: materialSearchForm.materialName,
      category: materialSearchForm.category
    })
    
    if (response.code === 200) {
      materialList.value = response.data.rows
      materialPagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取原料列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 分页处理
const handleMaterialSizeChange = (size) => {
  materialPagination.pageSize = size
  getMaterialList()
}

const handleMaterialCurrentChange = (current) => {
  materialPagination.currentPage = current
  getMaterialList()
}

// 新建原料
const handleCreateMaterial = () => {
  isEditingMaterial.value = false
  Object.assign(materialForm, {
    materialId: '',
    materialName: '',
    category: '',
    unit: '',
    specStandard: ''
  })
  materialDialogVisible.value = true
}

// 编辑原料
const handleEditMaterial = (row) => {
  isEditingMaterial.value = true
  Object.assign(materialForm, row)
  materialDialogVisible.value = true
}

// 保存原料
const handleSaveMaterial = async () => {
  if (!materialFormRef.value) return
  
  try {
    await materialFormRef.value.validate()
    
    const response = await service.post('/raw/material/save', materialForm)
    
    if (response.code === 200) {
      ElMessage.success(isEditingMaterial.value ? '更新成功' : '创建成功')
      materialDialogVisible.value = false
      getMaterialList()
    } else {
      ElMessage.error(response.msg || (isEditingMaterial.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 删除原料
const handleDeleteMaterial = async (materialId) => {
  try {
    const response = await service.delete(`/raw/material/delete/${materialId}`)
    
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getMaterialList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 重置库存搜索表单
const resetStockForm = () => {
  stockSearchForm.materialId = ''
  stockSearchForm.batchNo = ''
  stockSearchForm.lowStock = false
}

// 获取库存列表
const getStockList = async () => {
  try {
    const response = await service.post('/raw/stock/list', {
      pageNum: stockPagination.currentPage,
      pageSize: stockPagination.pageSize,
      materialId: stockSearchForm.materialId,
      batchNo: stockSearchForm.batchNo,
      lowStock: stockSearchForm.lowStock
    })
    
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

// 分页处理
const handleStockSizeChange = (size) => {
  stockPagination.pageSize = size
  getStockList()
}

const handleStockCurrentChange = (current) => {
  stockPagination.currentPage = current
  getStockList()
}

// 新建库存
const handleCreateStock = () => {
  isEditingStock.value = false
  Object.assign(stockForm, {
    stockId: '',
    materialId: '',
    batchNo: '',
    quantity: '',
    unitPrice: '',
    warningThreshold: '',
    storageDate: '',
    supplierEnterpriseId: ''
  })
  stockDialogVisible.value = true
}

// 编辑库存
const handleEditStock = (row) => {
  isEditingStock.value = true
  Object.assign(stockForm, row)
  stockDialogVisible.value = true
}

// 保存库存
const handleSaveStock = async () => {
  if (!stockFormRef.value) return
  
  try {
    await stockFormRef.value.validate()
    
    const response = await service.post('/raw/stock/upsert', stockForm)
    
    if (response.code === 200) {
      ElMessage.success(isEditingStock.value ? '更新成功' : '创建成功')
      stockDialogVisible.value = false
      getStockList()
    } else {
      ElMessage.error(response.msg || (isEditingStock.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 调整库存
const handleAdjustStock = (stockId) => {
  currentStockId.value = stockId
  Object.assign(adjustForm, {
    changeQty: ''
  })
  adjustDialogVisible.value = true
}

// 保存调整
const handleSaveAdjust = async () => {
  if (!adjustFormRef.value) return
  
  try {
    await adjustFormRef.value.validate()
    
    const response = await service.post(`/raw/stock/adjust/${currentStockId.value}`, {
      changeQty: adjustForm.changeQty
    })
    
    if (response.code === 200) {
      ElMessage.success('调整成功')
      adjustDialogVisible.value = false
      getStockList()
    } else {
      ElMessage.error(response.msg || '调整失败')
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 删除库存
const handleDeleteStock = async (stockId) => {
  try {
    const response = await service.delete(`/raw/stock/delete/${stockId}`)
    
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getStockList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 初始化
onMounted(() => {
  getMaterialList()
  getStockList()
})
</script>

<style scoped>
.raw-material-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.tabs {
  margin-bottom: 20px;
}

.content-card {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  text-align: right;
}
</style>