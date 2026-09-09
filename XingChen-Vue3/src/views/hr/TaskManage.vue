<template>
  <div class="app-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>任务管理</span>
        </div>
      </template>

      <!-- 搜索区 -->
      <div class="filter-container">
        <el-form :inline="true" :model="queryParams" class="demo-form-inline" v-show="showSearch">
          <el-form-item label="任务标题">
            <el-input
              v-model="queryParams.taskTitle"
              placeholder="请输入任务标题"
              clearable
              style="width: 180px"
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="任务状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="待接受" value="0" />
              <el-option label="进行中" value="1" />
              <el-option label="待验收" value="2" />
              <el-option label="已完成" value="3" />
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
        <el-col :span="1.5">
          <el-button v-hasPermi="['hr:task:add']" type="primary" icon="Plus" @click="handleAdd">派发任务</el-button>
        </el-col>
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
        <el-table-column prop="taskContent" label="任务内容" min-width="200" align="center" show-overflow-tooltip />
        <el-table-column prop="assigneeName" label="接收人" width="110" align="center" />
        <el-table-column prop="creatorName" label="派发人" width="110" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="finishResult" label="完成结果" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column prop="rejectReason" label="驳回理由" min-width="150" align="center" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.rejectReason" class="reject-text">{{ row.rejectReason }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="派发时间" width="160" align="center" />
        <el-table-column label="操作" width="300" align="center" fixed="right">
          <template #default="{ row }">
            <!-- 接收人操作 -->
            <template v-if="isMine(row)">
              <el-button v-if="row.status === '0'" type="success" size="small" @click="handleAccept(row)">接受</el-button>
              <el-button v-if="row.status === '1'" type="primary" size="small" @click="openFinish(row)">完成</el-button>
              <el-button v-if="row.status === '2'" type="info" size="small" disabled>待验收</el-button>
              <el-button type="warning" size="small" @click="openAppeal(row)">申诉/提问</el-button>
            </template>
            <!-- 发起人操作（验收/驳回） -->
            <template v-if="canVerify(row)">
              <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" size="small" @click="handleReject(row)">驳回</el-button>
            </template>
            <!-- 发起人操作（删除已完成的自己发布的任务） -->
            <el-button
              v-if="canDelete(row)"
              type="danger"
              size="small"
              plain
              @click="handleDelete(row)"
            >
              删除
            </el-button>
            <span v-if="!isMine(row) && !canVerify(row) && !canDelete(row)">-</span>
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

    <!-- 派发任务对话框 -->
    <el-dialog :title="title" v-model="open" width="560px" append-to-body>
      <el-form ref="taskRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="任务标题" prop="taskTitle">
          <el-input v-model="form.taskTitle" placeholder="请输入任务标题" maxlength="200" />
        </el-form-item>
        <el-form-item label="任务内容" prop="taskContent">
          <el-input v-model="form.taskContent" type="textarea" :rows="5" placeholder="请输入任务内容" />
        </el-form-item>
        <el-form-item label="接收人" prop="assigneeId">
          <el-select v-model="form.assigneeId" placeholder="请选择接收人" filterable style="width: 100%">
            <el-option
              v-for="item in userOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 提交完成结果对话框 -->
    <el-dialog title="提交完成结果" v-model="finishOpen" width="560px" append-to-body>
      <el-alert
        v-if="finishRejectReason"
        :title="'上次驳回理由：' + finishRejectReason"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-form ref="finishRef" :model="finishForm" :rules="finishRules" label-width="80px">
        <el-form-item label="完成结果" prop="finishResult">
          <el-input
            v-model="finishForm.finishResult"
            type="textarea"
            :rows="5"
            placeholder="请填写任务完成结果说明"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFinish">提交</el-button>
          <el-button @click="finishOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 申诉/提问对话框 -->
    <el-dialog title="申诉/提问" v-model="appealOpen" width="560px" append-to-body>
      <el-form ref="appealRef" :model="appealForm" :rules="appealRules" label-width="80px">
        <el-form-item label="类型" prop="appealType">
          <el-radio-group v-model="appealForm.appealType">
            <el-radio value="1">申诉</el-radio>
            <el-radio value="2">提问</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="appealForm.content"
            type="textarea"
            :rows="5"
            placeholder="请输入申诉或提问内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitAppeal">提交</el-button>
          <el-button @click="appealOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listTask, addTask, acceptTask, finishTask, approveTask, rejectTask, delTask, addAppeal, listTaskUserOptions } from '@/api/hr/task'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const { proxy } = getCurrentInstance()

// 数据列表
const tableData = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)

// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  taskTitle: undefined,
  status: undefined
})

/** 查询列表 */
function getList() {
  loading.value = true
  listTask(queryParams.value).then(response => {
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
  queryParams.value.taskTitle = undefined
  queryParams.value.status = undefined
  queryParams.value.pageNum = 1
  getList()
}

// 获取状态对应的 Tag 类型（后端 status: "0"待接受, "1"进行中, "2"待验收, "3"已完成）
const getStatusType = (status) => {
  const statusMap = {
    '0': 'warning',
    '1': 'primary',
    '2': 'warning',
    '3': 'success'
  }
  return statusMap[status] || 'info'
}

// 获取状态对应的显示文本
const getStatusLabel = (status) => {
  const labelMap = {
    '0': '待接受',
    '1': '进行中',
    '2': '待验收',
    '3': '已完成'
  }
  return labelMap[status] || '未知状态'
}

// 判断当前任务是否指派给当前登录用户
const isMine = (row) => String(row.assigneeId) === String(userStore.id)

// ==================== 派发任务 ====================
const open = ref(false)
const title = ref('')
const userOptions = ref([])
const form = ref({})

const rules = {
  taskTitle: [{ required: true, message: '任务标题不能为空', trigger: 'blur' }],
  taskContent: [{ required: true, message: '任务内容不能为空', trigger: 'blur' }],
  assigneeId: [{ required: true, message: '请选择接收人', trigger: 'change' }]
}

/** 打开派发对话框 */
function handleAdd() {
  reset()
  // 加载启用状态的用户列表作为接收人候选（专用接口，无需用户管理权限）
  listTaskUserOptions().then(res => {
    userOptions.value = res.data
  })
  title.value = '派发任务'
  open.value = true
}

/** 表单重置 */
function reset() {
  form.value = { taskTitle: undefined, taskContent: undefined, assigneeId: undefined }
  proxy.resetForm('taskRef')
}

/** 取消按钮操作 */
function cancel() {
  open.value = false
  reset()
}

/** 提交派发 */
function submitForm() {
  proxy.$refs['taskRef'].validate(valid => {
    if (valid) {
      addTask(form.value).then(() => {
        ElMessage({ type: 'success', message: '任务派发成功' })
        open.value = false
        getList()
      })
    }
  })
}

// ==================== 接受/完成任务 ====================
/** 接受任务 */
function handleAccept(row) {
  ElMessageBox.confirm(
    `确认接受任务【${row.taskTitle}】吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    acceptTask(row.id).then(() => {
      ElMessage({ type: 'success', message: '已接受任务' })
      getList()
    })
  }).catch(() => {
    // 取消操作
  })
}

// ==================== 提交完成结果 ====================
const finishOpen = ref(false)
const finishForm = ref({})
const finishRejectReason = ref('')
const currentFinishId = ref(null)

const finishRules = {
  finishResult: [{ required: true, message: '完成结果不能为空', trigger: 'blur' }]
}

/** 打开完成结果对话框（被驳回后重新提交时显示上次驳回理由） */
function openFinish(row) {
  currentFinishId.value = row.id
  finishForm.value = { finishResult: row.finishResult || '' }
  finishRejectReason.value = row.rejectReason || ''
  finishOpen.value = true
}

/** 提交完成结果 */
function submitFinish() {
  proxy.$refs['finishRef'].validate(valid => {
    if (valid) {
      finishTask(currentFinishId.value, finishForm.value).then(() => {
        ElMessage({ type: 'success', message: '已提交，等待发起人验收' })
        finishOpen.value = false
        getList()
      })
    }
  })
}

// ==================== 验收/驳回 ====================
/** 当前用户是否可验收该任务（任务发起人或超级管理员，且处于待验收状态） */
const canVerify = (row) => {
  const isSuperAdmin = userStore.permissions.includes('*:*:*')
  return row.status === '2' && (isSuperAdmin || String(row.creatorId) === String(userStore.id))
}

/** 验收通过 */
function handleApprove(row) {
  ElMessageBox.confirm(
    `确认验收通过任务【${row.taskTitle}】吗？`,
    '验收确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success',
    }
  ).then(() => {
    approveTask(row.id).then(() => {
      ElMessage({ type: 'success', message: '验收通过，任务已完成' })
      getList()
    })
  }).catch(() => {
    // 取消操作
  })
}

/** 驳回任务（带理由） */
function handleReject(row) {
  ElMessageBox.prompt(`请输入驳回理由，任务【${row.taskTitle}】将退回进行中`, '驳回任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '驳回理由不能为空',
    type: 'warning'
  }).then(({ value }) => {
    rejectTask(row.id, { rejectReason: value }).then(() => {
      ElMessage({ type: 'success', message: '已驳回，任务退回进行中' })
      getList()
    })
  }).catch(() => {
    // 取消操作
  })
}

// ==================== 删除已完成任务 ====================
/** 当前用户是否可以删除该任务（任务发起人或超级管理员，且任务已完成） */
const canDelete = (row) => {
  const isSuperAdmin = userStore.permissions.includes('*:*:*')
  return String(row.status) === '3' && (isSuperAdmin || String(row.creatorId) === String(userStore.id))
}

/** 删除任务（连带删除该任务的申诉记录） */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确认删除任务【${row.taskTitle}】吗？删除后不可恢复，该任务的历史申诉也将一并删除。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    delTask(row.id).then(() => {
      ElMessage({ type: 'success', message: '任务已删除' })
      getList()
    })
  }).catch(() => {
    // 取消操作
  })
}

// ==================== 申诉/提问 ====================
const appealOpen = ref(false)
const appealForm = ref({})

const appealRules = {
  content: [{ required: true, message: '内容不能为空', trigger: 'blur' }]
}

/** 打开申诉/提问对话框 */
function openAppeal(row) {
  appealForm.value = { taskId: row.id, appealType: '1', content: '' }
  appealOpen.value = true
}

/** 提交申诉/提问 */
function submitAppeal() {
  proxy.$refs['appealRef'].validate(valid => {
    if (valid) {
      addAppeal(appealForm.value).then(() => {
        ElMessage({ type: 'success', message: '提交成功，等待管理员回复' })
        appealOpen.value = false
      })
    }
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
:deep(.el-table tbody tr:hover > td) {
  background-color: #f5f7fa !important;
}
.mb8 {
  margin-bottom: 8px;
}
.reject-text {
  color: #f56c6c;
}
</style>
