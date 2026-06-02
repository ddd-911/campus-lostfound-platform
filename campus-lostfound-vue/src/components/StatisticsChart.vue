<template>
  <div class="chart-container">
    <div v-if="chartType === 'pie'" ref="chartRef" style="height: 300px; width: 100%"></div>
    <div v-if="chartType === 'bar'" ref="chartRef" style="height: 300px; width: 100%"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  chartType: { type: String, default: 'pie' },
  data: { type: Array, default: () => [] },
  title: { type: String, default: '' }
})

const chartRef = ref(null)
let chartInstance = null

function initChart() {
  if (!chartRef.value) return
  if (chartInstance) chartInstance.dispose()
  chartInstance = echarts.init(chartRef.value)

  const option = props.chartType === 'pie' ? getPieOption() : getBarOption()
  chartInstance.setOption(option)
}

function getPieOption() {
  return {
    title: { text: props.title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['55%', '50%'],
      avoidLabelOverlap: true,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: props.data
    }]
  }
}

function getBarOption() {
  return {
    title: { text: props.title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0, data: ['失物', '拾物', '已认领'] },
    grid: { left: 50, right: 20, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: props.data.map(d => d.month) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '失物', type: 'bar', barWidth: '20%', data: props.data.map(d => d.lost), itemStyle: { color: '#409EFF' } },
      { name: '拾物', type: 'bar', barWidth: '20%', data: props.data.map(d => d.find), itemStyle: { color: '#67C23A' } },
      { name: '已认领', type: 'line', data: props.data.map(d => d.claimed), itemStyle: { color: '#E6A23C' } }
    ]
  }
}

onMounted(() => {
  nextTick(initChart)
})

watch(() => props.data, () => { nextTick(initChart) }, { deep: true })
</script>
