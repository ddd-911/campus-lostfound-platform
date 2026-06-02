<template>
  <el-card :body-style="{ padding: '0px' }" class="goods-card" shadow="hover" @click="goDetail">
    <div class="card-img" :style="{ backgroundColor: colorMap[typeId % colorMap.length] }">
      <el-icon :size="40" color="#fff"><Goods /></el-icon>
      <span class="img-placeholder">图片占位</span>
    </div>
    <div class="card-body">
      <div class="card-title">{{ goodsName }}</div>
      <div class="card-tags">
        <el-tag :type="lostType === 'find' ? 'success' : 'danger'" size="small">
          {{ lostType === 'lost' ? '失物' : '拾物' }}
        </el-tag>
        <el-tag type="info" size="small">{{ typeName }}</el-tag>
      </div>
      <div class="card-info">
        <el-icon :size="12"><Location /></el-icon>
        <span>{{ address }}</span>
      </div>
      <div class="card-info">
        <el-icon :size="12"><Clock /></el-icon>
        <span>{{ time }}</span>
      </div>
      <div class="card-footer">
        <el-tag :type="statusTagType" size="small" effect="plain">{{ statusText }}</el-tag>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  goodsName: String,
  typeId: Number,
  typeName: String,
  address: String,
  time: String,
  status: Number,
  statusText: String,
  lostType: { type: String, default: 'lost' }, // 'lost' | 'find'
  id: [Number, String]
})

const router = useRouter()

const colorMap = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#B37FEB']

const statusTagType = computed(() => {
  const map = { 0: 'info', 1: 'primary', 2: 'danger', 3: 'success' }
  return map[props.status] || 'info'
})

function goDetail() {
  router.push(`/goods-detail/${props.lostType}/${props.id}`)
}
</script>

<style scoped>
.goods-card {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.2s;
}
.goods-card:hover {
  transform: translateY(-4px);
}
.card-img {
  height: 140px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
}
.img-placeholder {
  margin-top: 6px;
  opacity: 0.7;
}
.card-body {
  padding: 12px;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-tags {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}
.card-info {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}
.card-footer {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}
</style>
