<template>
  <div>
    <h2 style="margin-bottom: 20px">停车记录</h2>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>费用统计</span>
          <el-tag v-if="records.length > 0" type="info">共 {{ records.length }} 条记录</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div style="text-align: center; padding: 10px;">
            <div style="font-size: 24px; font-weight: bold; color: #303133;">¥{{ totalBaseFee }}</div>
            <div style="color: #909399; font-size: 12px;">基础费用总计</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div style="text-align: center; padding: 10px;">
            <div style="font-size: 24px; font-weight: bold; color: #67c23c;">¥{{ totalDiscountFee }}</div>
            <div style="color: #909399; font-size: 12px;">优惠减免总计</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div style="text-align: center; padding: 10px;">
            <div style="font-size: 24px; font-weight: bold; color: #e6a23c;">¥{{ totalOvertimeFee }}</div>
            <div style="color: #909399; font-size: 12px;">超时费用总计</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div style="text-align: center; padding: 10px;">
            <div style="font-size: 24px; font-weight: bold; color: #f56c6c;">¥{{ totalPaidFee }}</div>
            <div style="color: #909399; font-size: 12px;">实际收入总计</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>停车明细</span>
          <el-tag v-if="hasDiscountRecords" type="warning">含优惠记录</el-tag>
        </div>
      </template>
      <el-table :data="records" border stripe>
        <el-table-column prop="plateNumber" label="车牌号" width="120" fixed />
        <el-table-column prop="spaceId" label="车位号" width="100" />
        <el-table-column prop="entryTime" label="入场时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.entryTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="exitTime" label="出场时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.exitTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="durationMinutes" label="停车时长" width="120">
          <template #default="{ row }">
            {{ formatDuration(row.durationMinutes) }}
          </template>
        </el-table-column>
        <el-table-column prop="parkingType" label="停车类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.parkingType === 'monthly' ? 'success' : 'info'" size="small">
              {{ row.parkingType === 'temporary' ? '临停' : '月卡' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="baseFee" label="基础费用" width="100">
          <template #default="{ row }">
            <span :style="{ textDecoration: row.discount > 0 ? 'line-through' : 'none', color: row.discount > 0 ? '#909399' : '#303133' }">
              ¥{{ row.baseFee }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="discount" label="优惠折扣" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.discount > 0" type="warning" size="small" effect="dark">
              {{ (row.discount * 100).toFixed(0) }}% 优惠
            </el-tag>
            <span v-else style="color: #909399;">无</span>
          </template>
        </el-table-column>
        <el-table-column label="优惠金额" width="100">
          <template #default="{ row }">
            <span v-if="row.discount > 0" style="color: #67c23c; font-weight: bold;">
              -¥{{ (row.baseFee * row.discount).toFixed(2) }}
            </span>
            <span v-else style="color: #909399;">¥0.00</span>
          </template>
        </el-table-column>
        <el-table-column prop="overtimeFee" label="超时费用" width="100">
          <template #default="{ row }">
            <span v-if="row.overtimeFee > 0" style="color: #f56c6c; font-weight: bold;">¥{{ row.overtimeFee }}</span>
            <span v-else style="color: #909399;">¥0.00</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalFee" label="实付金额" width="120" fixed="right">
          <template #default="{ row }">
            <el-tag type="danger" size="small" effect="dark" style="font-size: 13px; font-weight: bold;">
              ¥{{ row.totalFee.toFixed(2) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getRecords } from '../api/parking'

const records = ref([])

const totalBaseFee = computed(() => {
  return records.value.reduce((sum, r) => sum + r.baseFee, 0).toFixed(2)
})

const totalDiscountFee = computed(() => {
  return records.value.reduce((sum, r) => sum + (r.baseFee * r.discount), 0).toFixed(2)
})

const totalOvertimeFee = computed(() => {
  return records.value.reduce((sum, r) => sum + r.overtimeFee, 0).toFixed(2)
})

const totalPaidFee = computed(() => {
  return records.value.reduce((sum, r) => sum + r.totalFee, 0).toFixed(2)
})

const hasDiscountRecords = computed(() => {
  return records.value.some(r => r.discount > 0)
})

const loadData = async () => {
  try {
    const res = await getRecords()
    records.value = res.data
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

onMounted(() => {
  loadData()
})
</script>
