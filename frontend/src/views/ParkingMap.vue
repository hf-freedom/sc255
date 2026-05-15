<template>
  <div>
    <h2 style="margin-bottom: 20px">车位地图</h2>
    <el-card style="margin-bottom: 20px">
      <div style="display: flex; gap: 20px; margin-bottom: 10px; flex-wrap: wrap">
        <span><span style="display: inline-block; width: 20px; height: 20px; background: #67C23A; margin-right: 5px"></span>可用</span>
        <span><span style="display: inline-block; width: 20px; height: 20px; background: #E6A23C; margin-right: 5px"></span>已占用</span>
        <span><span style="display: inline-block; width: 20px; height: 20px; background: #909399; margin-right: 5px"></span>已预约</span>
        <span><span style="display: inline-block; width: 20px; height: 20px; background: #F56C6C; margin-right: 5px"></span>故障</span>
        <span><span style="display: inline-block; width: 20px; height: 20px; background: #409EFF; margin-right: 5px"></span>特殊车位</span>
      </div>
    </el-card>
    <el-card v-for="zone in ['A', 'B', 'C', 'D']" :key="zone" style="margin-bottom: 20px">
      <template #header>
        <span>{{ zone }} 区域</span>
        <el-tag type="info" size="small" style="margin-left: 10px">共 {{ getZoneSpaces(zone).length }} 个车位</el-tag>
      </template>
      <div style="display: flex; flex-wrap: wrap; gap: 10px">
        <div
          v-for="space in getZoneSpaces(zone)"
          :key="space.id"
          @click="handleSpaceClick(space)"
          style="width: 90px; height: 70px; display: flex; flex-direction: column; align-items: center; justify-content: center; border-radius: 4px; cursor: pointer; color: white; font-size: 12px; transition: all 0.3s"
          :style="{ background: getSpaceColor(space), transform: hoveredSpace === space.id ? 'scale(1.1)' : 'scale(1)' }"
          @mouseenter="hoveredSpace = space.id"
          @mouseleave="hoveredSpace = ''"
        >
          <span style="font-weight: bold; font-size: 14px">{{ space.id }}</span>
          <span style="font-size: 10px">{{ getSpaceTypeText(space.type) }}</span>
          <el-icon v-if="space.fault" style="font-size: 14px; margin-top: 2px"><Warning /></el-icon>
          <el-icon v-else-if="space.reserved" style="font-size: 14px; margin-top: 2px"><Clock /></el-icon>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="detailDialogVisible" title="车位详情" width="500px">
      <el-descriptions v-if="currentSpace" :column="2" border>
        <el-descriptions-item label="车位编号">{{ currentSpace.id }}</el-descriptions-item>
        <el-descriptions-item label="所属区域">{{ currentSpace.zone }}区</el-descriptions-item>
        <el-descriptions-item label="车位类型">{{ getSpaceTypeText(currentSpace.type) }}</el-descriptions-item>
        <el-descriptions-item label="车位状态">
          <el-tag :type="getStatusType(currentSpace)">{{ getStatusText(currentSpace) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentSpace.special" label="特殊类型">
          {{ currentSpace.specialType === 'new_energy' ? '新能源车专用' : '固定用户专用' }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentSpace.fault" label="故障原因" :span="2">
          {{ currentSpace.faultReason || '未知' }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentSpace.reservedVehicleId" label="预约车辆">
          {{ currentSpace.reservedVehicleId }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentSpace.assignedVehicleId" label="占用车辆">
          {{ currentSpace.assignedVehicleId }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button v-if="currentSpace && !currentSpace.fault" type="warning" @click="showReportFaultDialog">
          上报故障
        </el-button>
        <el-button v-if="currentSpace && currentSpace.fault" type="success" @click="handleFixFault">
          修复故障
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="faultDialogVisible" title="上报故障" width="400px">
      <el-form :model="faultForm" label-width="80px">
        <el-form-item label="车位编号">
          <el-input v-model="faultForm.spaceId" disabled />
        </el-form-item>
        <el-form-item label="故障原因">
          <el-select v-model="faultForm.reason" placeholder="请选择故障原因">
            <el-option label="设备故障" value="设备故障" />
            <el-option label="地锁损坏" value="地锁损坏" />
            <el-option label="电路问题" value="电路问题" />
            <el-option label="地面损坏" value="地面损坏" />
            <el-option label="其他原因" value="其他原因" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="faultDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReportFault">确认上报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSpaces, reportFault, fixFault } from '../api/parking'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Warning, Clock } from '@element-plus/icons-vue'

const spaces = ref([])
const hoveredSpace = ref('')
const detailDialogVisible = ref(false)
const faultDialogVisible = ref(false)
const currentSpace = ref(null)
const faultForm = ref({
  spaceId: '',
  reason: '设备故障'
})

const loadData = async () => {
  try {
    const res = await getSpaces()
    spaces.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const getZoneSpaces = (zone) => {
  return spaces.value.filter(s => s.zone === zone).sort((a, b) => a.id.localeCompare(b.id))
}

const getSpaceColor = (space) => {
  if (space.fault) return '#F56C6C'
  if (space.reserved) return '#909399'
  if (space.status === 'occupied') return '#E6A23C'
  if (space.special) return '#409EFF'
  return '#67C23A'
}

const getSpaceTypeText = (type) => {
  const map = { small: '小型', medium: '中型', large: '大型' }
  return map[type] || type
}

const getStatusType = (space) => {
  if (space.fault) return 'danger'
  if (space.reserved) return 'info'
  if (space.status === 'occupied') return 'warning'
  return 'success'
}

const getStatusText = (space) => {
  if (space.fault) return '故障'
  if (space.reserved) return '已预约'
  if (space.status === 'occupied') return '已占用'
  return '可用'
}

const handleSpaceClick = (space) => {
  currentSpace.value = space
  detailDialogVisible.value = true
}

const showReportFaultDialog = () => {
  faultForm.value.spaceId = currentSpace.value.id
  faultForm.value.reason = '设备故障'
  detailDialogVisible.value = false
  faultDialogVisible.value = true
}

const confirmReportFault = async () => {
  try {
    const res = await reportFault(faultForm.value)
    ElMessage.success(`故障已上报，影响 ${res.data.length} 个预约已自动迁移`)
    faultDialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const handleFixFault = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要修复车位 ${currentSpace.value.id} 的故障吗？`,
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await fixFault(currentSpace.value.id)
    ElMessage.success('故障已修复，车位恢复可用')
    detailDialogVisible.value = false
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>
