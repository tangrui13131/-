<template>
  <div class="app-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>申诉管理</span>
        </div>
      </template>

      <!-- 搜索区 -->
      <div class="filter-container">
        <el-form :inline="true" :model="queryParams" class="demo-form-inline" v-show="showSearch">
          <el-form-item label="类型">
            <el-select v-model="queryParams.appealType" placeholder="请选择类型" clearable style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="申诉" value="1" />
              <el-option label="提问" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="待回复" value="0" />
              <el-option label="已回复" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 工具栏 -->
      <el-row :gutter="10" class="mb8">
        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        border
        fit
        highlight-current-row
      >
        <el-table-column prop="taskTitle" label="任务标题" min-width="160" align="center" show-overflow-tooltip />
        <el-table-column prop="userName" label="申诉人" width="110" align="center" />
        <el-table-column prop="creatorName" label="派发人" width="110" align="center" />
        <el-table-column prop="appealType" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getAppealType(row.appealType)">
              {{ getAppealTypeLabel(row.appealType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="申诉/提问内容" min-width="220" align="center" show-overflow-tooltip />
        <el-table-column prop="reply" label="管理员回复" min-width="200" align="center" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.reply">{{ row.reply }}</span>
            <span v-else class="no-reply">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="160" align="center" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="canReply(row)"
              type="primary"
              size="small"
              @click="handleReply(row)"
            >
              回复
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listAppeal, replyAppeal } from '@/api/hr/task'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()

// 数据列表
const tableData = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)

// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  appealType: undefined,
  status: undefined
})

/** 查询列表 */
function getList() {
  loading.value = true
  listAppeal(queryParams.value).then(response => {
    tableData.value = response.rows
    total.value = response.total
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.appealType = undefined
  queryParams.value.status = undefined
  queryParams.value.pageNum = 1
  getList()
}

// 类型对应 Tag（后端 appealType: "1"申诉, "2"提问）
const getAppealType = (appealType) => ({
  '1': 'warning',
  '2': 'info'
}[appealType] || 'info')

const getAppealTypeLabel = (appealType) => ({
  '1': '申诉',
  '2': '提问'
}[appealType] || '未知')

// 状态对应 Tag（后端 status: "0"待回复, "1"已回复）
const getStatusType = (status) => ({
  '0': 'warning',
  '1': 'success'
}[status] || 'info')

const getStatusLabel = (status) => ({
  '0': '待回复',
  '1': '已回复'
}[status] || '未知状态')

/** 当前用户是否可以回复该申诉（仅任务派发人本人或超级管理员可回复，且待回复状态） */
const canReply = (row) => {
  const isSuperAdmin = userStore.permissions.includes('*:*:*')
  return row.status === '0' && (isSuperAdmin || String(row.creatorId) === String(userStore.id))
}

/** 回复申诉 */
function handleReply(row) {
  ElMessageBox.prompt('请输入回复内容', `回复【${row.userName}】的${getAppealTypeLabel(row.appealType)}`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '回复内容不能为空',
    type: 'primary'
  }).then(({ value }) => {
    replyAppeal(row.id, { reply: value }).then(() => {
      ElMessage({
        type: 'success',
        message: '回复成功',
      })
      getList()
    })
  }).catch(() => {
    // 取消操作
  })
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.box-card {
  width: 100%;
}
.card-header {
  font-size: 18px;
  font-weight: bold;
}
.filter-container {
  margin-bottom: 20px;
}
.no-reply {
  color: #999999;
}
:deep(.el-table tbody tr:hover > td) {
  background-color: #f5f7fa !important;
}
.mb8 {
  margin-bottom: 8px;
}
</style>
