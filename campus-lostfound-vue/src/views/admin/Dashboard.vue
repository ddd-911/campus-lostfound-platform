<template>
  <div>
    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>物品类型占比</template>
          <StatisticsChart chart-type="pie" :data="statData.typeStats" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>月度发布趋势</template>
          <StatisticsChart chart-type="bar" :data="statData.monthlyTrend" />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" style="margin-top:16px">
      <div style="text-align:center;padding:20px">
        <h2 style="color:#409EFF;font-size:36px">{{ statData.claimRate }}%</h2>
        <p style="color:#909399;margin-top:4px">整体认领完成率</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import StatisticsChart from '@/components/StatisticsChart.vue'
import { getStatistics } from '@/api/adminApi'

const statCards = ref([
  { label: '总失物数', value: 0 },
  { label: '总拾物数', value: 0 },
  { label: '已认领数', value: 0 },
  { label: '用户总数', value: 0 }
])

const statData = ref({
  typeStats: [],
  monthlyTrend: [],
  claimRate: 0
})

onMounted(async () => {
  const res = await getStatistics()
  if (res.code === 200) {
    const d = res.data
    statCards.value = [
      { label: '总失物数', value: d.totalLost },
      { label: '总拾物数', value: d.totalFind },
      { label: '已认领数', value: d.totalClaimed },
      { label: '用户总数', value: d.totalUsers }
    ]
    statData.value = d
  }
})
</script>

<style scoped>
.stat-card { text-align: center; padding: 8px 0; }
.stat-value { font-size: 32px; font-weight: 700; color: #409EFF; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
</style>
