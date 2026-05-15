<template>
  <div>
    <h2 style="margin-bottom: 20px">预约管理</h2>
    
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>预约统计</span>
          <div style="display: flex; align-items: center; gap: 10px">
            <el-badge :value="expiringCount" :hidden="expiringCount === 0" type="warning" class="item">
              <span style="font-size: 13px; color: #606266">即将过期</span>
            </el-badge>
            <el-button size="small" @click="loadData">
              <el-icon><Refresh /></el-icon>刷新
            </el-button>
          </div>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-statistic title="总预约数" :value="stats.total" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="有效预约" :value="stats.active">
            <template #suffix>
              <el-tag type="success" size="small">有效</el-tag>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="已迁移" :value="stats.migrated">
            <template #suffix>
              <el-tag type="warning" size="small">迁移</el-tag>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="已过期" :value="stats.expired">
            <template #suffix>
              <el-tag type="danger" size="small">过期</el-tag>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
      <div style="margin-top: 15px; padding: 10px; background: #fff7e6; border-radius: 4px; display: flex; align-items: center; gap: 10px">
        <el-icon style="color: #e6a23c; font-size: 18px"><Warning /></el-icon>
        <span style="color: #e6a23c; font-size: 13px">
          预约超时自动释放：预约后 30 分钟未入场，系统将自动释放车位
        </span>
      </div>
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>创建预约</span>
      </template>
      <el-form :model="reserveForm" label-width="100px" inline>
        <el-form-item label="车牌号">
          <el-input v-model="reserveForm.plateNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="车辆类型">
          <el-select v-model="reserveForm.type" placeholder="请选择">
            <el-option label="轿车" value="car" />
            <el-option label="SUV" value="suv" />
          </el-select>
        </el-form-item>
        <el-form-item label="新能源车">
          <el-switch v-model="reserveForm.isNewEnergy" />
        </el-form-item>
        <el-form-item label="固定用户">
          <el-switch v-model="reserveForm.isFixedUser" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleReserve">预约车位</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>预约列表</span>
          <el-radio-group v-model="statusFilter" size="small">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="active">有效</el-radio-button>
            <el-radio-button value="migrated">已迁移</el-radio-button>
            <el-radio-button value="expired">已过期</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <el-table :data="filteredReservations" border :row-class-name="tableRowClassName">
        <el-table-column prop="plateNumber" label="车牌号" width="140">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'expired'" type="danger" size="small" effect="dark">
              {{ row.plateNumber }}
            </el-tag>
            <el-tag v-else-if="row.status === 'migrated'" type="warning" size="small" effect="dark">
              {{ row.plateNumber }}
            </el-tag>
            <span v-else>{{ row.plateNumber }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="spaceId" label="预约车位" width="120">
          <template #default="{ row }">
            <span v-if="row.status === 'migrated'" style="text-decoration: line-through; color: #909399">
              {{ row.originalSpaceId || row.spaceId }}
            </span>
            <span v-else>{{ row.spaceId }}</span>
          </template>
        </el-table-column>
        <el-table-column v-if="statusFilter === 'all' || statusFilter === 'migrated'" label="迁移信息" width="150">
          <template #default="{ row }">
            <span v-if="row.status === 'migrated'" style="color: #E6A23C">
              → {{ row.spaceId }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="reserveTime" label="预约时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.reserveTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" width="180">
          <template #default="{ row }">
            <span :style="{ color: getExpireTimeColor(row) }">
              {{ formatTime(row.expireTime) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="剩余时间" width="160">
          <template #default="{ row }">
            <div v-if="row.status === 'active'" style="display: flex; align-items: center; gap: 5px">
              <el-progress
                :percentage="getExpirePercentage(row)"
                :color="getProgressColor(row)"
                :stroke-width="8"
                style="flex: 1"
              />
              <span :style="{ color: getCountdownColor(row), fontWeight: 'bold', fontSize: '12px' }">
                {{ getCountdown(row) }}
              </span>
            </div>
            <el-tag v-else-if="row.status === 'expired'" type="danger" size="small" effect="dark">
              <el-icon style="margin-right: 3px"><Clock /></el-icon>已超时释放
            </el-tag>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="140">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" :effect="row.status === 'expired' || row.status === 'migrated' ? 'dark' : 'light'">
              <el-icon v-if="row.status === 'expired'" style="margin-right: 3px"><Lock /></el-icon>
              <el-icon v-else-if="row.status === 'migrated'" style="margin-right: 3px"><Switch /></el-icon>
              <el-icon v-else-if="row.status === 'active'" style="margin-right: 3px"><Timer /></el-icon>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'active'"
              type="danger"
              size="small"
              @click="handleCancel(row.id)"
            >
              取消预约
            </el-button>
            <el-button
              v-if="row.status === 'migrated'"
              type="info"
              size="small"
              @click="showMigrateDetail(row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="row.status === 'expired'"
              type="warning"
              size="small"
              @click="handleReserveAgain(row)"
            >
              重新预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="migrateDetailVisible" title="预约迁移详情" width="450px">
      <el-descriptions v-if="currentReservation" :column="1" border>
        <el-descriptions-item label="车牌号">{{ currentReservation.plateNumber }}</el-descriptions-item>
        <el-descriptions-item label="原车位">
          <el-tag type="danger" size="small">{{ currentReservation.originalSpaceId || currentReservation.spaceId }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="新车位">
          <el-tag type="success" size="small">{{ currentReservation.spaceId }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="迁移原因">
          <el-tag type="warning">原车位故障</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ formatTime(currentReservation.reserveTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="info">已自动迁移</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="migrateDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { createReservation, cancelReservation, getReservations } from '../api/parking'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Switch, Warning, Clock, Lock, Timer } from '@element-plus/icons-vue'

const reserveForm = ref({
  plateNumber: '',
  type: 'car',
  parkingType: 'temporary',
  isNewEnergy: false,
  isFixedUser: false
})

const reservations = ref([])
const statusFilter = ref('all')
const migrateDetailVisible = ref(false)
const currentReservation = ref(null)
const now = ref(new Date())
let refreshTimer = null

const stats = computed(() => {
  const total = reservations.value.length
  const active = reservations.value.filter(r => r.status === 'active').length
  const migrated = reservations.value.filter(r => r.status === 'migrated').length
  const expired = reservations.value.filter(r => r.status === 'expired').length
  return { total, active, migrated, expired }
})

const expiringCount = computed(() => {
  return reservations.value.filter(r => {
    if (r.status !== 'active') return false
    const remain = new Date(r.expireTime) - now.value
    return remain > 0 && remain < 10 * 60 * 1000
  }).length
})

const filteredReservations = computed(() => {
  if (statusFilter.value === 'all') {
    return reservations.value
  }
  return reservations.value.filter(r => r.status === statusFilter.value)
})

const loadData = async () => {
  try {
    const res = await getReservations()
    reservations.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const handleReserve = async () => {
  if (!reserveForm.value.plateNumber) {
    ElMessage.warning('请输入车牌号')
    return
  }
  try {
    const res = await createReservation(reserveForm.value)
    ElMessage.success(`预约成功，车位：${res.data.spaceId}，30分钟内有效`)
    reserveForm.value.plateNumber = ''
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelReservation(id)
    ElMessage.success('取消成功，车位已释放')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const handleReserveAgain = (row) => {
  reserveForm.value.plateNumber = row.plateNumber
  ElMessage.info('已填充车牌号，请点击预约按钮重新预约')
}

const showMigrateDetail = (row) => {
  currentReservation.value = row
  migrateDetailVisible.value = true
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const getCountdown = (row) => {
  if (row.status !== 'active') return '-'
  const remain = new Date(row.expireTime) - now.value
  if (remain <= 0) return '已超时'
  const minutes = Math.floor(remain / 60000)
  const seconds = Math.floor((remain % 60000) / 1000)
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

const getCountdownColor = (row) => {
  if (row.status !== 'active') return '#909399'
  const remain = new Date(row.expireTime) - now.value
  if (remain <= 0) return '#F56C6C'
  if (remain < 5 * 60 * 1000) return '#F56C6C'
  if (remain < 10 * 60 * 1000) return '#E6A23C'
  return '#67C23A'
}

const getProgressColor = (row) => {
  if (row.status !== 'active') return '#909399'
  const remain = new Date(row.expireTime) - now.value
  if (remain <= 0) return '#F56C6C'
  if (remain < 5 * 60 * 1000) return '#F56C6C'
  if (remain < 10 * 60 * 1000) return '#E6A23C'
  return '#67C23A'
}

const getExpirePercentage = (row) => {
  if (row.status !== 'active') return 100
  const total = 30 * 60 * 1000
  const remain = new Date(row.expireTime) - now.value
  const used = total - remain
  const percent = (used / total) * 100
  return Math.min(100, Math.max(0, percent))
}

const getExpireTimeColor = (row) => {
  if (row.status === 'expired') return '#F56C6C'
  if (row.status !== 'active') return '#909399'
  const remain = new Date(row.expireTime) - now.value
  if (remain < 5 * 60 * 1000) return '#F56C6C'
  if (remain < 10 * 60 * 1000) return '#E6A23C'
  return '#303133'
}

const tableRowClassName = ({ row }) => {
  if (row.status === 'expired') return 'expired-row'
  if (row.status === 'active') {
    const remain = new Date(row.expireTime) - now.value
    if (remain < 5 * 60 * 1000) return 'expiring-soon-row'
  }
  return ''
}

const getStatusType = (status) => {
  const map = { active: 'success', used: 'info', cancelled: 'info', expired: 'danger', migrated: 'warning' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { active: '预约中', used: '已使用', cancelled: '已取消', expired: '超时释放', migrated: '已迁移' }
  return map[status] || status
}

onMounted(() => {
  loadData()
  refreshTimer = setInterval(() => {
    now.value = new Date()
    if (Math.floor(now.value.getTime() / 10000) % 3 === 0) {
      loadData()
    }
  }, 1000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style>
.expired-row {
  background-color: #fef0f0 !important;
}

.expiring-soon-row {
  background-color: #fdf6ec !important;
}
</style>
