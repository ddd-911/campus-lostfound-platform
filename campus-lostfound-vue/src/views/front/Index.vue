<template>
  <div class="index-page" style="padding-top: 60px;">
    <!-- 搜索栏 -->
    <div class="search-section">
      <div class="search-box">
        <el-input v-model="searchKeyword" placeholder="搜索物品名称、关键词..." size="large" clearable
          @keyup.enter="doSearch" style="max-width: 500px">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" size="large" @click="doSearch">搜索</el-button>
      </div>
    </div>

    <!-- 智能匹配推荐 -->
    <div class="section">
      <div class="section-title">
        <el-icon :size="22" color="#E6A23C"><Lightning /></el-icon>
        <span>智能匹配推荐</span>
        <el-tag type="warning" size="small" effect="plain">AI 智能匹配</el-tag>
      </div>
      <div v-if="matchList.length === 0" class="empty-tip">暂无匹配推荐</div>
      <el-row :gutter="16" class="match-row">
        <el-col v-for="(item, idx) in matchList" :key="idx" :xs="24" :sm="12" :md="6" style="margin-bottom: 16px">
          <el-card shadow="hover" class="match-card" @click="$router.push(`/goods-detail/lost/${item.lostId}`)">
            <div class="match-rate">{{ item.matchRate }}</div>
            <div class="match-label">匹配度</div>
            <div class="match-items">
              <div class="match-item"><el-tag type="danger" size="small">失</el-tag> {{ item.lostName }}</div>
              <div class="match-item"><el-tag type="success" size="small">拾</el-tag> {{ item.findName }}</div>
            </div>
            <div class="match-info">{{ item.lostAddress }} · {{ item.findAddress }}</div>
            <div class="match-reason">{{ item.reason }}</div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分类筛选 -->
    <div class="section">
      <div class="section-title">
        <el-icon :size="20"><List /></el-icon>
        <span>全部物品</span>
      </div>
      <div class="filter-bar">
        <el-radio-group v-model="lostType" size="small" @change="fetchList">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="lost">失物</el-radio-button>
          <el-radio-button value="find">拾物</el-radio-button>
        </el-radio-group>
        <el-radio-group v-model="typeFilter" size="small" @change="fetchList" style="margin-left: 12px">
          <el-radio-button value="">全部分类</el-radio-button>
          <el-radio-button v-for="t in types" :key="t.id" :value="t.id">{{ t.typeName }}</el-radio-button>
        </el-radio-group>
      </div>
      <el-row :gutter="16">
        <el-col v-for="item in goodsList" :key="item.id" :xs="12" :sm="8" :md="6" style="margin-bottom: 16px">
          <GoodsCard
            :goods-name="item.goodsName"
            :type-id="item.typeId"
            :type-name="item.typeName"
            :address="item.lostAddress || item.findAddress"
            :time="item.lostTime || item.findTime"
            :status="item.status"
            :status-text="item.statusText"
            :lost-type="item._type || lostType"
            :id="item.id"
          />
        </el-col>
      </el-row>
      <div v-if="goodsList.length === 0" class="empty-tip">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import GoodsCard from '@/components/GoodsCard.vue'
import { getLostList } from '@/api/lostApi'
import { getFindList } from '@/api/findApi'
import { getGoodsTypes, smartMatch } from '@/api/messageApi'

const searchKeyword = ref('')
const lostType = ref('')
const typeFilter = ref('')
const types = ref([])
const goodsList = ref([])
const matchList = ref([])

function fmtStatus(s) {
  return { 0: '待审核', 1: '审核通过', 2: '已驳回', 3: '已认领完成' }[s] || '未知'
}

async function fetchList() {
  if (lostType.value === 'lost' || lostType.value === '') {
    const res = await getLostList({
      typeId: typeFilter.value || undefined,
      keyword: searchKeyword.value || undefined
    })
    if (res.code === 200 && lostType.value !== 'find') {
      goodsList.value = (res.data.records || []).map(i => ({ ...i, _type: 'lost', statusText: fmtStatus(i.status) }))
    }
  }
  if (lostType.value === 'find') {
    const res = await getFindList({
      typeId: typeFilter.value || undefined,
      keyword: searchKeyword.value || undefined
    })
    if (res.code === 200) {
      goodsList.value = (res.data.records || []).map(i => ({ ...i, _type: 'find', statusText: fmtStatus(i.status) }))
    }
  }
  if (lostType.value === '') {
    const res2 = await getFindList({
      typeId: typeFilter.value || undefined,
      keyword: searchKeyword.value || undefined
    })
    if (res2.code === 200) {
      const findItems = (res2.data.records || []).map(i => ({ ...i, _type: 'find', statusText: fmtStatus(i.status) }))
      goodsList.value = [...goodsList.value, ...findItems]
    }
  }
}

async function loadMatch() {
  const res = await smartMatch()
  if (res.code === 200) matchList.value = res.data || []
}

async function loadTypes() {
  const res = await getGoodsTypes()
  if (res.code === 200) types.value = res.data || []
}

function doSearch() {
  fetchList()
}

onMounted(() => {
  loadTypes()
  loadMatch()
  fetchList()
})
</script>

<style scoped>
.index-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 40px;
}
.search-section {
  background: linear-gradient(135deg, #409EFF 0%, #79bbff 100%);
  padding: 40px 20px;
  text-align: center;
}
.search-box {
  display: flex;
  justify-content: center;
  gap: 12px;
  max-width: 600px;
  margin: 0 auto;
}
.section {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}
.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #303133;
}
.filter-bar {
  margin-bottom: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}
.match-card {
  cursor: pointer;
  text-align: center;
  border-radius: 12px;
  transition: transform 0.2s;
}
.match-card:hover {
  transform: translateY(-4px);
}
.match-rate {
  font-size: 28px;
  font-weight: 700;
  color: #E6A23C;
  margin-top: 8px;
}
.match-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
}
.match-items {
  text-align: left;
  margin-bottom: 8px;
}
.match-item {
  font-size: 13px;
  margin-bottom: 4px;
  color: #606266;
}
.match-info {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}
.match-reason {
  font-size: 11px;
  color: #c0c4cc;
}
.empty-tip {
  text-align: center;
  font-size: 14px;
  color: #c0c4cc;
  padding: 40px 0;
}
</style>
