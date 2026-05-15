<template>
  <div>
    <h2 style="margin-bottom: 20px">车辆管理</h2>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>计费规则说明</span>
          <el-tag type="info">临停 ¥10/小时 | 月卡 ¥300/月</el-tag>
        </div>
      </template>
      <el-row :gutter="30">
        <el-col :span="12">
          <div style="padding: 15px; background: #ecf5ff; border-radius: 8px; border: 1px solid #b3d8ff;">
            <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 10px;">
              <el-icon style="font-size: 20px; color: #409eff;"><Tickets /></el-icon>
              <span style="font-weight: bold; color: #409eff; font-size: 15px;">临时停车计费</span>
            </div>
            <ul style="margin: 0; padding-left: 20px; color: #606266; font-size: 13px; line-height: 2;">
              <li>前 <strong>30分钟</strong> 免费</li>
              <li>超过30分钟后，<strong>¥10/小时</strong></li>
              <li>每日封顶 <strong>¥80</strong></li>
              <li>可享受优惠折扣</li>
            </ul>
          </div>
        </el-col>
        <el-col :span="12">
          <div style="padding: 15px; background: #f0f9eb; border-radius: 8px; border: 1px solid #c2e7b0;">
            <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 10px;">
              <el-icon style="font-size: 20px; color: #67c23c;"><Wallet /></el-icon>
              <span style="font-weight: bold; color: #67c23c; font-size: 15px;">月租车辆计费</span>
            </div>
            <ul style="margin: 0; padding-left: 20px; color: #606266; font-size: 13px; line-height: 2;">
              <li>月卡费用 <strong>¥300/月</strong></li>
              <li>单次入场 <strong>24小时内</strong> 免费</li>
              <li>超过24小时，超时费 <strong>¥15/小时</strong></li>
              <li>不享受额外折扣</li>
            </ul>
          </div>
        </el-col>
      </el-row>
    </el-card>
    <el-card style="margin-bottom: 20px">
      <el-row :gutter="20">
        <el-col :span="12">
          <h4 style="margin-bottom: 15px; display: flex; align-items: center; gap: 8px;">
            <el-icon><Plus /></el-icon>
            车辆入场
          </h4>
          <el-form :model="entryForm" label-width="100px">
            <el-form-item label="车牌号">
              <el-input v-model="entryForm.plateNumber" placeholder="请输入车牌号" clearable />
            </el-form-item>
            <el-form-item label="车辆类型">
              <el-select v-model="entryForm.type" placeholder="请选择" style="width: 100%;">
                <el-option label="轿车" value="car" />
                <el-option label="SUV" value="suv" />
                <el-option label="货车" value="truck" />
              </el-select>
            </el-form-item>
            <el-form-item label="停车类型">
              <el-radio-group v-model="entryForm.parkingType" style="width: 100%;">
                <el-radio value="temporary" style="display: flex; align-items: center; padding: 10px; border: 2px solid #b3d8ff; border-radius: 8px; margin-bottom: 10px; background: #ecf5ff;" :style="{ borderColor: entryForm.parkingType === 'temporary' ? '#409eff' : '#b3d8ff' }">
                  <div>
                    <div style="font-weight: bold; color: #409eff; margin-bottom: 5px;">
                      <el-icon style="margin-right: 5px;"><Tickets /></el-icon>
                      临时停车
                    </div>
                    <div style="font-size: 12px; color: #606266;">按小时计费，¥10/小时</div>
                  </div>
                </el-radio>
                <el-radio value="monthly" style="display: flex; align-items: center; padding: 10px; border: 2px solid #c2e7b0; border-radius: 8px; background: #f0f9eb;" :style="{ borderColor: entryForm.parkingType === 'monthly' ? '#67c23c' : '#c2e7b0' }">
                  <div>
                    <div style="font-weight: bold; color: #67c23c; margin-bottom: 5px;">
                      <el-icon style="margin-right: 5px;"><Wallet /></el-icon>
                      月租车辆
                    </div>
                    <div style="font-size: 12px; color: #606266;">24小时内免费，超时¥15/小时</div>
                  </div>
                </el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="新能源车">
              <el-switch v-model="entryForm.isNewEnergy" active-color="#67c23c" />
            </el-form-item>
            <el-form-item label="固定用户">
              <el-switch v-model="entryForm.isFixedUser" active-color="#409eff" />
            </el-form-item>
            <el-form-item label="优惠折扣" v-if="entryForm.parkingType === 'temporary'">
              <el-select v-model="entryForm.discount" placeholder="请选择优惠" style="width: 100%;">
                <el-option label="无优惠" :value="0.0" />
                <el-option label="9折优惠" :value="0.1" />
                <el-option label="8折优惠" :value="0.2" />
                <el-option label="7折优惠" :value="0.3" />
                <el-option label="5折优惠" :value="0.5" />
                <el-option label="免费停车" :value="1.0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" @click="handleEntry" style="width: 100%;">
                <el-icon style="margin-right: 5px;"><Park /></el-icon>
                确认入场
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <h4 style="margin-bottom: 15px; display: flex; align-items: center; gap: 8px;">
            <el-icon><Money /></el-icon>
            车辆出场结算
          </h4>
          <el-form :model="exitForm" label-width="100px">
            <el-form-item label="车牌号">
              <el-input v-model="exitForm.plateNumber" placeholder="请输入车牌号" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="danger" size="large" @click="handleExit" style="width: 100%;">
                <el-icon style="margin-right: 5px;"><CreditCard /></el-icon>
                立即结算出场
              </el-button>
            </el-form-item>
          </el-form>
          <div v-if="lastExitRecord" style="margin-top: 20px;">
            <el-alert
              :title="lastExitRecord.parkingType === 'monthly' ? '月卡车辆结算' : '临时停车结算'"
              type="success"
              :closable="false"
              show-icon
              style="margin-bottom: 15px;"
            />
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="车牌号">
                <el-tag type="info" size="small">{{ lastExitRecord.plateNumber }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="停车时长">
                <strong>{{ formatDuration(lastExitRecord.durationMinutes) }}</strong>
              </el-descriptions-item>
              <el-descriptions-item label="计费类型">
                <el-tag :type="lastExitRecord.parkingType === 'monthly' ? 'success' : 'primary'" size="small">
                  {{ lastExitRecord.parkingType === 'monthly' ? '月卡车辆' : '临时停车' }}
                </el-tag>
              </el-descriptions-item>
              <template v-if="lastExitRecord.parkingType === 'monthly'">
                <el-descriptions-item label="免费时段">
                  <span style="color: #67c23c;">24小时内免费</span>
                </el-descriptions-item>
                <el-descriptions-item label="超时时长">
                  <span :style="{ color: lastExitRecord.overtimeFee > 0 ? '#f56c6c' : '#909399' }">
                    {{ lastExitRecord.overtimeFee > 0 ? formatDuration(Math.floor(lastExitRecord.overtimeFee / 15 * 60)) : '未超时' }}
                  </span>
                </el-descriptions-item>
                <el-descriptions-item label="超时费用">
                  <span :style="{ color: lastExitRecord.overtimeFee > 0 ? '#f56c6c' : '#909399', fontWeight: 'bold' }">
                    {{ lastExitRecord.overtimeFee > 0 ? '¥' + lastExitRecord.overtimeFee : '¥0.00' }}
                  </span>
                </el-descriptions-item>
              </template>
              <template v-else>
                <el-descriptions-item label="基础费用">
                  <span :style="{ textDecoration: lastExitRecord.discount > 0 ? 'line-through' : 'none', color: lastExitRecord.discount > 0 ? '#909399' : '#303133' }">
                    ¥{{ lastExitRecord.baseFee }}
                  </span>
                </el-descriptions-item>
                <el-descriptions-item label="优惠折扣" v-if="lastExitRecord.discount > 0">
                  <el-tag type="warning" size="small">
                    {{ (lastExitRecord.discount * 100).toFixed(0) }}% 优惠
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="优惠减免" v-if="lastExitRecord.discount > 0">
                  <span style="color: #67c23c; font-weight: bold;">
                    -¥{{ (lastExitRecord.baseFee * lastExitRecord.discount).toFixed(2) }}
                  </span>
                </el-descriptions-item>
                <el-descriptions-item label="超时费用">
                  <span :style="{ color: lastExitRecord.overtimeFee > 0 ? '#f56c6c' : '#909399' }">
                    {{ lastExitRecord.overtimeFee > 0 ? '¥' + lastExitRecord.overtimeFee : '¥0.00' }}
                  </span>
                </el-descriptions-item>
              </template>
              <el-descriptions-item label="实付总额" label-class-name="total-fee-label">
                <span style="color: #f56c6c; font-weight: bold; font-size: 20px;">
                  ¥{{ lastExitRecord.totalFee.toFixed(2) }}
                </span>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
      </el-row>
    </el-card>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>在场车辆</span>
          <div style="display: flex; gap: 10px;">
            <el-tag type="info">共 {{ parkedVehicles.length }} 辆</el-tag>
            <el-tag type="success">月卡 {{ monthlyCount }} 辆</el-tag>
            <el-tag type="primary">临停 {{ temporaryCount }} 辆</el-tag>
          </div>
        </div>
      </template>
      <el-table :data="parkedVehicles" border stripe>
        <el-table-column prop="plateNumber" label="车牌号" width="120" fixed />
        <el-table-column prop="type" label="车辆类型" width="100">
          <template #default="{ row }">
            {{ row.type === 'car' ? '轿车' : row.type === 'suv' ? 'SUV' : '货车' }}
          </template>
        </el-table-column>
        <el-table-column prop="parkingType" label="计费类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.parkingType === 'monthly' ? 'success' : 'primary'" size="small">
              <el-icon style="margin-right: 3px;">
                <Wallet v-if="row.parkingType === 'monthly'" />
                <Tickets v-else />
              </el-icon>
              {{ row.parkingType === 'temporary' ? '临时停车' : '月卡车辆' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentSpaceId" label="车位号" width="100" />
        <el-table-column prop="entryTime" label="入场时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.entryTime) }}
          </template>
        </el-table-column>
        <el-table-column label="已停时长" width="120">
          <template #default="{ row }">
            <el-tag :type="getParkingDurationType(row)" size="small">
              {{ getParkingDuration(row.entryTime) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="discount" label="优惠" width="100" v-if="hasTemporaryVehicles">
          <template #default="{ row }">
            <el-tag v-if="row.parkingType === 'temporary' && row.discount > 0" type="warning" size="small">
              {{ (row.discount * 100).toFixed(0) }}% 优惠
            </el-tag>
            <span v-else-if="row.parkingType === 'temporary'" style="color: #909399;">无</span>
            <span v-else style="color: #67c23c;">月卡免费</span>
          </template>
        </el-table-column>
        <el-table-column label="费用预估" width="150">
          <template #default="{ row }">
            <div v-if="row.parkingType === 'monthly'">
              <div style="color: #67c23c; font-weight: bold;">24小时内免费</div>
              <div v-if="isOver24Hours(row.entryTime)" style="color: #f56c6c; font-size: 12px;">
                已超时！¥15/小时
              </div>
            </div>
            <div v-else>
              <div style="color: #e6a23c; font-weight: bold;">¥{{ calculateEstimatedFee(row) }}</div>
              <div style="font-size: 12px; color: #909399;">¥10/小时，封顶¥80</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag type="success" size="small">{{ row.status === 'parking' ? '停放中' : row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { vehicleEntry, vehicleExit, getVehicles } from '../api/parking'
import { ElMessage } from 'element-plus'
import { Tickets, Wallet, Plus, Park, Money, CreditCard } from '@element-plus/icons-vue'

const entryForm = ref({
  plateNumber: '',
  type: 'car',
  parkingType: 'temporary',
  isNewEnergy: false,
  isFixedUser: false,
  discount: 0.0
})

const exitForm = ref({
  plateNumber: ''
})

const vehicles = ref([])
const lastExitRecord = ref(null)

const parkedVehicles = computed(() => {
  return vehicles.value.filter(v => v.status === 'parking')
})

const monthlyCount = computed(() => {
  return parkedVehicles.value.filter(v => v.parkingType === 'monthly').length
})

const temporaryCount = computed(() => {
  return parkedVehicles.value.filter(v => v.parkingType === 'temporary').length
})

const hasTemporaryVehicles = computed(() => {
  return temporaryCount.value > 0
})

const loadData = async () => {
  try {
    const res = await getVehicles()
    vehicles.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const handleEntry = async () => {
  if (!entryForm.value.plateNumber) {
    ElMessage.warning('请输入车牌号')
    return
  }
  try {
    const res = await vehicleEntry(entryForm.value)
    const typeText = entryForm.value.parkingType === 'monthly' ? '月卡车辆' : '临时停车'
    let msg = `${typeText}入场成功，分配车位：${res.data.id}`
    if (entryForm.value.parkingType === 'temporary' && entryForm.value.discount > 0) {
      msg += `（已享${(entryForm.value.discount * 100).toFixed(0)}%优惠）`
    }
    ElMessage.success(msg)
    entryForm.value.plateNumber = ''
    entryForm.value.discount = 0.0
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const handleExit = async () => {
  if (!exitForm.value.plateNumber) {
    ElMessage.warning('请输入车牌号')
    return
  }
  try {
    const res = await vehicleExit(exitForm.value)
    lastExitRecord.value = res.data
    const typeText = res.data.parkingType === 'monthly' ? '月卡车辆' : '临时停车'
    ElMessage.success(`${typeText}出场成功，实付：¥${res.data.totalFee.toFixed(2)}`)
    exitForm.value.plateNumber = ''
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const formatDuration = (minutes) => {
  if (minutes < 60) return `${minutes}分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return `${hours}小时${mins}分钟`
}

const getParkingDuration = (entryTime) => {
  if (!entryTime) return '-'
  const minutes = Math.floor((new Date() - new Date(entryTime)) / 60000)
  return formatDuration(minutes)
}

const getParkingDurationType = (row) => {
  if (!row.entryTime) return 'info'
  const minutes = Math.floor((new Date() - new Date(row.entryTime)) / 60000)
  if (row.parkingType === 'monthly' && minutes > 24 * 60) return 'danger'
  if (minutes > 8 * 60) return 'warning'
  return 'info'
}

const isOver24Hours = (entryTime) => {
  if (!entryTime) return false
  const minutes = Math.floor((new Date() - new Date(entryTime)) / 60000)
  return minutes > 24 * 60
}

const calculateEstimatedFee = (vehicle) => {
  if (!vehicle.entryTime) return '0.00'
  const minutes = Math.floor((new Date() - new Date(vehicle.entryTime)) / 60000)
  if (minutes <= 30) return '0.00'
  const hours = Math.ceil((minutes - 30) / 60)
  let baseFee = hours * 10
  if (baseFee > 80) baseFee = 80
  const discountFee = baseFee * vehicle.discount
  return (baseFee - discountFee).toFixed(2)
}

onMounted(() => {
  loadData()
  setInterval(() => {
    if (vehicles.value.length > 0) {
      vehicles.value = [...vehicles.value]
    }
  }, 30000)
})
</script>

<style scoped>
.total-fee-label {
  font-weight: bold;
  color: #f56c6c;
}

.el-descriptions :deep(.el-descriptions__label) {
  width: 120px;
}
</style>
