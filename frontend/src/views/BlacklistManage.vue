<template>
  <div>
    <h2 style="margin-bottom: 20px">黑名单管理</h2>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>添加黑名单</span>
      </template>
      <el-form :model="blacklistForm" label-width="100px" inline>
        <el-form-item label="车牌号">
          <el-input v-model="blacklistForm.plateNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="blacklistForm.reason" placeholder="请输入原因" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleAdd">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card>
      <template #header>
        <span>黑名单列表</span>
      </template>
      <el-table :data="blacklist" border>
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="reason" label="原因" />
        <el-table-column prop="createTime" label="添加时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="blockCount" label="拦截次数" width="100" />
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="active" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.active ? 'danger' : 'info'" size="small">
              {{ row.active ? '生效中' : '已移除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.active"
              type="success"
              size="small"
              @click="handleRemove(row.plateNumber)"
            >移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { addToBlacklist, removeFromBlacklist, getBlacklist } from '../api/parking'
import { ElMessage, ElMessageBox } from 'element-plus'

const blacklistForm = ref({
  plateNumber: '',
  reason: '',
  operator: 'admin'
})

const blacklist = ref([])

const loadData = async () => {
  try {
    const res = await getBlacklist()
    blacklist.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = async () => {
  if (!blacklistForm.value.plateNumber) {
    ElMessage.warning('请输入车牌号')
    return
  }
  try {
    await addToBlacklist(blacklistForm.value)
    ElMessage.success('添加成功')
    blacklistForm.value.plateNumber = ''
    blacklistForm.value.reason = ''
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const handleRemove = async (plateNumber) => {
  try {
    await ElMessageBox.confirm('确定要移出黑名单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await removeFromBlacklist(plateNumber)
    ElMessage.success('移除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

onMounted(() => {
  loadData()
})
</script>
