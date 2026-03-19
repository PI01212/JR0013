<template>
  <div class="purchase-order-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>原料采购订单管理</span>
          <el-button type="primary" @click="handleCreateOrder">
            <el-icon><Plus /></el-icon>
            新建采购订单
          </el-button>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="采购订单号">
              <el-input v-model="searchForm.purchaseOrderNo" placeholder="请输入订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="原料ID">
              <el-input v-model="searchForm.materialId" type="number" placeholder="请输入原料ID" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态">
                <el-option label="待匹配" value="PENDING_MATCH" />
                <el-option label="已匹配" value="MATCHED" />
                <el-option label="已完成" value="COMPLETED" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="日期范围">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24" class="text-right">
            <el-button @click="resetForm">重置</el-button>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 订单列表 -->
    <el-card class="list-card">
      <el-table :data="orderList" style="width: 100%">
        <el-table-column prop="purchaseOrderId" label="订单ID" width="100" />
        <el-table-column prop="purchaseOrderNo" label="订单号" min-width="150" />
        <el-table-column label="原料" min-width="150">
          <template #default="scope">
            {{ getMaterialName(scope.row.materialId) || scope.row.materialId }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="unitPrice" label="单价" width="100" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expectedArrivalDate" label="期望到货日期" width="150" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.purchaseOrderId)">
              查看
            </el-button>
            <el-button size="small" type="primary" @click="handleUpdateOrder(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="warning" @click="handleMatchRequest(scope.row.purchaseOrderId)">
              匹配需求
            </el-button>
            <el-button size="small" type="success" @click="handleCompleteOrder(scope.row.purchaseOrderId)">
              标记完成
            </el-button>
            <el-button size="small" type="danger" @click="handleCancelOrder(scope.row.purchaseOrderId)">
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新建/编辑订单对话框 -->
    <el-dialog
      v-model="orderDialogVisible"
      :title="isEditing ? '编辑采购订单' : '新建采购订单'"
      width="50%"
    >
      <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" label-width="120px">
        <el-form-item label="原料" prop="materialId">
          <el-select v-model="orderForm.materialId" placeholder="请选择原料">
            <el-option
              v-for="material in materialList"
              :key="material.materialId"
              :label="material.materialName"
              :value="material.materialId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="orderForm.quantity" type="number" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input v-model="orderForm.unitPrice" type="number" placeholder="请输入单价" />
        </el-form-item>
        <el-form-item label="供应商备注">
          <el-input v-model="orderForm.supplierRemark" type="textarea" placeholder="请输入供应商备注" />
        </el-form-item>
        <el-form-item label="交付要求">
          <el-input v-model="orderForm.deliveryRequirement" type="textarea" placeholder="请输入交付要求" />
        </el-form-item>
        <el-form-item label="期望到货日期" prop="expectedArrivalDate">
          <el-date-picker
            v-model="orderForm.expectedArrivalDate"
            type="date"
            placeholder="请选择期望到货日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="关联需求单ID列表">
          <el-input
            v-model="orderForm.requestIds"
            placeholder="请输入需求单ID，多个用逗号分隔"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="orderDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveOrder">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 匹配需求对话框 -->
    <el-dialog
      v-model="matchDialogVisible"
      title="匹配需求单"
      width="40%"
    >
      <el-form :model="matchForm" :rules="matchRules" ref="matchFormRef" label-width="120px">
        <el-form-item label="采购订单ID" prop="purchaseOrderId">
          <el-input v-model="matchForm.purchaseOrderId" type="number" disabled />
        </el-form-item>
        <el-form-item label="需求单ID列表" prop="requestIds">
          <el-input
            v-model="matchForm.requestIds"
            type="textarea"
            placeholder="请输入需求单ID，多个用逗号分隔"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="matchDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveMatch">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 完成订单对话框 -->
    <el-dialog
      v-model="completeDialogVisible"
      title="标记订单完成"
      width="40%"
    >
      <el-form :model="completeForm" :rules="completeRules" ref="completeFormRef" label-width="120px">
        <el-form-item label="采购订单ID" prop="purchaseOrderId">
          <el-input v-model="completeForm.purchaseOrderId" type="number" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="completeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveComplete">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="60%"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单ID">{{ orderDetail.purchaseOrderId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ orderDetail.purchaseOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="原料">{{ getMaterialName(orderDetail.materialId) || orderDetail.materialId }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ orderDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="单价">{{ orderDetail.unitPrice }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ orderDetail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(orderDetail.status) }}</el-descriptions-item>
        <el-descriptions-item label="期望到货日期">{{ orderDetail.expectedArrivalDate }}</el-descriptions-item>
        <el-descriptions-item label="供应商备注">{{ orderDetail.supplierRemark }}</el-descriptions-item>
        <el-descriptions-item label="交付要求">{{ orderDetail.deliveryRequirement }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ orderDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ orderDetail.updateTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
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

// 搜索表单
const searchForm = reactive({
  purchaseOrderNo: '',
  materialId: '',
  status: '',
  startDate: '',
  endDate: ''
})

const dateRange = ref([])

// 订单列表
const orderList = ref([])

// 参考数据列表
const materialList = ref([])
const userList = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框状态
const orderDialogVisible = ref(false)
const matchDialogVisible = ref(false)
const completeDialogVisible = ref(false)
const detailDialogVisible = ref(false)

// 编辑状态
const isEditing = ref(false)

// 表单数据
const orderForm = reactive({
  purchaseOrderId: '',
  materialId: '',
  quantity: '',
  unitPrice: '',
  supplierRemark: '',
  deliveryRequirement: '',
  expectedArrivalDate: '',
  requestIds: ''
})

const matchForm = reactive({
  purchaseOrderId: '',
  requestIds: ''
})

const completeForm = reactive({
  purchaseOrderId: ''
})

// 订单详情
const orderDetail = reactive({})

// 表单验证规则
const orderRules = {
  materialId: [{ required: true, message: '请选择原料', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  unitPrice: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  expectedArrivalDate: [{ required: true, message: '请选择期望到货日期', trigger: 'blur' }]
}

const matchRules = {
  purchaseOrderId: [{ required: true, message: '请输入采购订单ID', trigger: 'blur' }],
  requestIds: [{ required: true, message: '请输入需求单ID列表', trigger: 'blur' }]
}

const completeRules = {
  purchaseOrderId: [{ required: true, message: '请输入采购订单ID', trigger: 'blur' }]
}

// 表单引用
const orderFormRef = ref(null)
const matchFormRef = ref(null)
const completeFormRef = ref(null)

// 获取参考数据
const getReferenceData = async () => {
  try {
    // 获取原料列表
    const materialResponse = await service.get('/raw/list-simple')
    if (materialResponse.code === 200) {
      materialList.value = materialResponse.data
    }
    
    // 获取用户列表
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
  }
}

// 根据ID获取原料名称
const getMaterialName = (materialId) => {
  if (!materialId) return ''
  const material = materialList.value.find(item => item.materialId === materialId)
  return material ? material.materialName : ''
}

// 根据ID获取用户名称
const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

// 状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'PENDING_MATCH':
      return 'info'
    case 'MATCHED':
      return 'warning'
    case 'COMPLETED':
      return 'success'
    default:
      return ''
  }
}

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'PENDING_MATCH':
      return '待匹配'
    case 'MATCHED':
      return '已匹配'
    case 'COMPLETED':
      return '已完成'
    default:
      return status
  }
}

// 重置表单
const resetForm = () => {
  searchForm.purchaseOrderNo = ''
  searchForm.materialId = ''
  searchForm.status = ''
  dateRange.value = []
  searchForm.startDate = ''
  searchForm.endDate = ''
}

// 搜索
const handleSearch = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    searchForm.startDate = dateRange.value[0]
    searchForm.endDate = dateRange.value[1]
  } else {
    searchForm.startDate = ''
    searchForm.endDate = ''
  }
  pagination.currentPage = 1
  getOrderList()
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getOrderList()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getOrderList()
}

// 获取订单列表
const getOrderList = async () => {
  try {
    const response = await service.post('/order/purchase/list', {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      purchaseOrderNo: searchForm.purchaseOrderNo,
      materialId: searchForm.materialId,
      status: searchForm.status,
      startDate: searchForm.startDate,
      endDate: searchForm.endDate
    })
    
    if (response.code === 200) {
      orderList.value = response.data.rows
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取订单列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 新建订单
const handleCreateOrder = () => {
  isEditing.value = false
  Object.assign(orderForm, {
    purchaseOrderId: '',
    materialId: '',
    quantity: '',
    unitPrice: '',
    supplierRemark: '',
    deliveryRequirement: '',
    expectedArrivalDate: '',
    requestIds: ''
  })
  orderDialogVisible.value = true
}

// 编辑订单
const handleUpdateOrder = (row) => {
  isEditing.value = true
  Object.assign(orderForm, {
    purchaseOrderId: row.purchaseOrderId,
    materialId: row.materialId,
    quantity: row.quantity,
    unitPrice: row.unitPrice,
    supplierRemark: row.supplierRemark,
    deliveryRequirement: row.deliveryRequirement,
    expectedArrivalDate: row.expectedArrivalDate,
    requestIds: row.requestIds ? row.requestIds.join(',') : ''
  })
  orderDialogVisible.value = true
}

// 保存订单
const handleSaveOrder = async () => {
  if (!orderFormRef.value) return
  
  try {
    await orderFormRef.value.validate()
    
    const requestData = {
      ...orderForm,
      requestIds: orderForm.requestIds ? orderForm.requestIds.split(',').map(id => parseInt(id)) : []
    }
    
    let response
    if (isEditing.value) {
      response = await service.put('/order/purchase/update', requestData)
    } else {
      response = await service.post('/order/purchase/create', requestData)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEditing.value ? '更新成功' : '创建成功')
      orderDialogVisible.value = false
      getOrderList()
    } else {
      ElMessage.error(response.msg || (isEditing.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 匹配需求
const handleMatchRequest = (purchaseOrderId) => {
  Object.assign(matchForm, {
    purchaseOrderId: purchaseOrderId,
    requestIds: ''
  })
  matchDialogVisible.value = true
}

// 保存匹配
const handleSaveMatch = async () => {
  if (!matchFormRef.value) return
  
  try {
    await matchFormRef.value.validate()
    
    const requestData = {
      purchaseOrderId: matchForm.purchaseOrderId,
      requestIds: matchForm.requestIds.split(',').map(id => parseInt(id))
    }
    
    const response = await service.post('/order/purchase/match', requestData)
    
    if (response.code === 200) {
      ElMessage.success('匹配成功')
      matchDialogVisible.value = false
      getOrderList()
    } else {
      ElMessage.error(response.msg || '匹配失败')
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 标记完成
const handleCompleteOrder = (purchaseOrderId) => {
  Object.assign(completeForm, {
    purchaseOrderId: purchaseOrderId
  })
  completeDialogVisible.value = true
}

// 保存完成
const handleSaveComplete = async () => {
  if (!completeFormRef.value) return
  
  try {
    await completeFormRef.value.validate()
    
    const response = await service.post('/order/purchase/complete', completeForm)
    
    if (response.code === 200) {
      ElMessage.success('标记完成成功')
      completeDialogVisible.value = false
      getOrderList()
    } else {
      ElMessage.error(response.msg || '标记完成失败')
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 取消订单
const handleCancelOrder = async (purchaseOrderId) => {
  try {
    const response = await service.delete(`/order/purchase/cancel/${purchaseOrderId}`)
    
    if (response.code === 200) {
      ElMessage.success('取消成功')
      getOrderList()
    } else {
      ElMessage.error(response.msg || '取消失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 查看详情
const handleViewDetail = async (purchaseOrderId) => {
  try {
    const response = await service.get(`/order/purchase/detail/${purchaseOrderId}`)
    
    if (response.code === 200) {
      Object.assign(orderDetail, response.data)
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 初始化
onMounted(async () => {
  await getReferenceData()
  getOrderList()
})
</script>

<style scoped>
.purchase-order-container {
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

.search-card {
  margin-bottom: 20px;
}

.list-card {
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