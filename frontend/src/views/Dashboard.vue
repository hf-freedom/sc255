<template>
  <div>
    <h2 style="margin-bottom: 20px">数据统计</h2>
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 36px; color: #409EFF">{{ stats.totalSpaces }}</div>
            <div style="color: #909399">总车位</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 36px; color: #67C23A">{{ stats.availableSpaces }}</div>
            <div style="color: #909399">可用车位</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 36px; color: #E6A23C">{{ stats.occupiedSpaces }}</div>
            <div style="color: #909399">已占用</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 36px; color: #F56C6C">{{ stats.faultSpaces }}</div>
            <div style="color: #909399">故障车位</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 28px; color: #409EFF">{{ stats.utilizationRate }}%</div>
            <div style="color: #909399">车位利用率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 28px; color: #67C23A">{{ stats.todayEntryCount }}</div>
            <div style="color: #909399">今日入场</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 28px; color: #E6A23C">¥{{ stats.todayRevenue }}</div>
            <div style="color: #909399">今日收入</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-card>
      <template #header>
        <span>实时数据</span>
        <el-button type="primary" size="small" style="float: right" @click="loadData">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="预约车位">{{ stats.reservedSpaces }}</el-descriptions-item>
        <el-descriptions-item label="超时停车">{{ stats.overtimeCount }}</el-descriptions-item>
        <el-descriptions-item label="今日出场">{{ stats.todayExitCount }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStatistics } from '../api/parking'

const stats = ref({
  totalSpaces: 0,
  availableSpaces: 0,
  occupiedSpaces: 0,
  reservedSpaces: 0,
  faultSpaces: 0,
  utilizationRate: 0,
  todayEntryCount: 0,
  todayExitCount: 0,
  todayRevenue: 0,
  overtimeCount: 0
})

const loadData = async () => {
  try {
    const res = await getStatistics()
    stats.value = res.data
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>
