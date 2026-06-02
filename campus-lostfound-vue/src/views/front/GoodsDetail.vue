<template>
  <div class="detail-page" style="padding-top: 60px;">
    <div v-if="loading" style="text-align:center;padding:80px 0"><el-icon class="is-loading" :size="32"><Loading /></el-icon><p>加载中...</p></div>
    <div v-else-if="!goodsInfo" style="text-align:center;padding:80px 0"><el-empty description="物品不存在" /></div>

    <div v-else class="detail-container">
      <el-row :gutter="24">
        <!-- 左：图片区 -->
        <el-col :xs="24" :md="10">
          <div class="img-area" :style="{ backgroundColor: colorMap[goodsInfo.typeId % colorMap.length] }">
            <el-icon :size="60" color="#fff"><Goods /></el-icon>
            <p style="color:#fff;opacity:0.8;margin-top:8px">物品图片占位</p>
          </div>
        </el-col>

        <!-- 右：信息区 -->
        <el-col :xs="24" :md="14">
          <h1 class="goods-title">{{ goodsInfo.goodsName }}</h1>
          <div class="goods-tags" style="margin:12px 0">
            <el-tag :type="isLost ? 'danger' : 'success'" size="medium">{{ isLost ? '失物' : '拾物' }}</el-tag>
            <el-tag type="info" size="medium">{{ goodsInfo.typeName }}</el-tag>
            <el-tag :type="statusTagType" size="medium" effect="dark">{{ fmtStatus(goodsInfo.status) }}</el-tag>
          </div>
          <el-descriptions :column="2" border style="margin:16px 0">
            <el-descriptions-item label="地点" :span="2">
              <el-icon><Location /></el-icon> {{ isLost ? goodsInfo.lostAddress : goodsInfo.findAddress }}
            </el-descriptions-item>
            <el-descriptions-item label="时间" :span="2">
              <el-icon><Clock /></el-icon> {{ isLost ? goodsInfo.lostTime : goodsInfo.findTime }}
            </el-descriptions-item>
            <el-descriptions-item label="发布人">
              <el-avatar :size="24" icon="UserFilled" /> {{ goodsInfo.userName }}
            </el-descriptions-item>
            <el-descriptions-item label="联系方式">{{ goodsInfo.phone || '暂无' }}</el-descriptions-item>
          </el-descriptions>
          <div class="desc-box">
            <h4 style="margin-bottom:8px;color:#606266">物品描述</h4>
            <p style="color:#333;line-height:1.8">{{ goodsInfo.goodsDesc || '暂无描述' }}</p>
          </div>

          <!-- 操作按钮 -->
          <div v-if="!isOwner" style="margin-top:16px">
            <!-- 拾物 → 认领；失物 → 提供线索 -->
            <template v-if="isLost">
              <el-button type="warning" size="large" @click="showClaimDialog = true" :disabled="goodsInfo.status === 3">
                {{ goodsInfo.status === 3 ? '已找回' : '我捡到了' }}
              </el-button>
              <p style="font-size:12px;color:#909399;margin-top:6px">联系发布人：{{ goodsInfo.phone || '暂无' }}</p>
            </template>
            <template v-else>
              <el-button type="primary" size="large" @click="showClaimDialog = true" :disabled="goodsInfo.status === 3">
                {{ goodsInfo.status === 3 ? '已认领完成' : '认领此物品' }}
              </el-button>
            </template>
          </div>
          <div v-else style="margin-top:16px">
            <el-tag type="info">这是你发布的物品</el-tag>
          </div>
        </el-col>
      </el-row>

      <!-- 留言区 -->
      <div class="message-section">
        <h3><el-icon><ChatLineSquare /></el-icon> 留言咨询（{{ messages.length }}）</h3>
        <div class="message-list">
          <div v-for="msg in messages" :key="msg.id" class="message-item">
            <el-avatar :size="36" icon="UserFilled" style="background:#409EFF" />
            <div class="msg-content">
              <div class="msg-header">
                <span class="msg-user">{{ msg.fromUserName }}</span>
                <span class="msg-time">{{ msg.createTime }}</span>
              </div>
              <div class="msg-text">{{ msg.content }}</div>
            </div>
          </div>
          <div v-if="messages.length === 0" class="empty-tip">暂无留言，快来留言吧</div>
        </div>
        <div class="message-input">
          <el-input v-model="newMessage" type="textarea" :rows="2" placeholder="输入你的留言..." />
          <el-button type="primary" @click="sendMessage" style="margin-top:8px">发表留言</el-button>
        </div>
      </div>

      <!-- 操作弹窗 -->
      <el-dialog v-model="showClaimDialog" :title="isLost ? '提供线索' : '认领申请'" width="400px">
        <el-form :model="claimForm">
          <el-form-item :label="isLost ? '物品信息' : '认领描述'">
            <el-input v-model="claimForm.applyDesc" type="textarea" :rows="4"
              :placeholder="isLost ? '请描述你捡到的物品特征、发现地点等信息' : '请描述物品特征以证明是你的，如品牌、颜色、特殊标记等'" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showClaimDialog = false">取消</el-button>
          <el-button :type="isLost ? 'warning' : 'primary'" @click="submitClaim" :loading="claimLoading">
            {{ isLost ? '提交线索' : '提交申请' }}
          </el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store'
import { getLostDetail } from '@/api/lostApi'
import { getFindDetail } from '@/api/findApi'
import { getMessages, addMessage, submitClaim as submitClaimApi } from '@/api/messageApi'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const loading = ref(true)
const goodsInfo = ref(null)
const isLost = computed(() => route.params.type === 'lost')
const messages = ref([])
const newMessage = ref('')
const showClaimDialog = ref(false)
const claimLoading = ref(false)
const claimForm = ref({ applyDesc: '' })
const colorMap = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#B37FEB']

const isOwner = computed(() => goodsInfo.value?.userId === userInfo.value?.id)

function fmtStatus(s) {
  return { 0: '待审核', 1: '审核通过', 2: '已驳回', 3: '已认领完成' }[s] || '未知'
}
const statusTagType = computed(() => {
  const map = { 0: 'info', 1: 'primary', 2: 'danger', 3: 'success' }
  return map[goodsInfo.value?.status] || 'info'
})

async function loadDetail() {
  loading.value = true
  const id = route.params.id
  const api = isLost.value ? getLostDetail : getFindDetail
  const res = await api(id)
  if (res.code === 200) goodsInfo.value = res.data
  loading.value = false
}

async function loadMessages() {
  const type = isLost.value ? 1 : 2
  const res = await getMessages(type, route.params.id)
  if (res.code === 200) messages.value = res.data || []
}

async function sendMessage() {
  if (!newMessage.value.trim()) return ElMessage.warning('请输入留言内容')
  const type = isLost.value ? 1 : 2
  const res = await addMessage({
    publishType: type,
    publishId: Number(route.params.id),
    fromUserId: userInfo.value?.id || 1,
    content: newMessage.value.trim()
  })
  if (res.code === 200) {
    ElMessage.success('留言成功')
    newMessage.value = ''
    loadMessages()
  }
}

async function submitClaim() {
  if (!claimForm.value.applyDesc.trim()) return ElMessage.warning('请填写认领描述')
  claimLoading.value = true
  const type = isLost.value ? 1 : 2
  const res = await submitClaimApi({
    publishType: type,
    publishId: Number(route.params.id),
    applyUserId: userInfo.value?.id || 1,
    applyDesc: claimForm.value.applyDesc.trim()
  })
  claimLoading.value = false
  if (res.code === 200) {
    ElMessage.success(isLost.value ? '线索已提交，失主会尽快联系你' : '认领申请已提交，等待发布者确认')
    showClaimDialog.value = false
    claimForm.value.applyDesc = ''
  }
}

onMounted(() => {
  loadDetail()
  loadMessages()
})
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 60px;
}
.detail-container {
  max-width: 1000px;
  margin: 20px auto;
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.img-area {
  height: 300px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.goods-title {
  font-size: 22px;
  color: #303133;
}
.desc-box {
  background: #fafafa;
  padding: 16px;
  border-radius: 8px;
  margin-top: 8px;
}
.message-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
.message-section h3 {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 16px;
}
.message-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f2f2f2;
}
.msg-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}
.msg-user {
  font-weight: 600;
  font-size: 13px;
  color: #409EFF;
}
.msg-time {
  font-size: 12px;
  color: #c0c4cc;
}
.msg-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}
.message-input {
  margin-top: 16px;
}
.empty-tip {
  text-align: center;
  color: #c0c4cc;
  padding: 20px 0;
}
</style>
