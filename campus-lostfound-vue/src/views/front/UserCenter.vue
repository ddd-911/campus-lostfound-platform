<template>
  <div class="center-page" style="padding-top: 60px;">
    <div class="center-container">
      <el-row :gutter="20">
        <!-- 左侧菜单 -->
        <el-col :xs="24" :md="6">
          <div class="user-card">
            <el-avatar :size="80" icon="UserFilled" style="background:#409EFF" />
            <h3>{{ userStore.userInfo?.realName }}</h3>
            <p class="user-id">学号：{{ userStore.userInfo?.username }}</p>
            <p class="user-phone">{{ userStore.userInfo?.phone }}</p>
          </div>
          <el-menu :default-active="activeMenu" class="side-menu" @select="handleMenuSelect">
            <el-menu-item index="info"><el-icon><User /></el-icon>个人信息</el-menu-item>
            <el-menu-item index="my-lost"><el-icon><CircleCloseFilled /></el-icon>我的失物</el-menu-item>
            <el-menu-item index="my-find"><el-icon><CircleCheckFilled /></el-icon>我的拾物</el-menu-item>
            <el-menu-item index="my-claims"><el-icon><List /></el-icon>我的认领</el-menu-item>
            <el-menu-item index="received-claims"><el-icon><Message /></el-icon>收到的申请</el-menu-item>
          </el-menu>
        </el-col>

        <!-- 右侧内容 -->
        <el-col :xs="24" :md="18">
          <div class="content-card">
            <!-- 个人信息 -->
            <div v-if="activeMenu === 'info'">
              <h3>个人信息</h3>
              <el-form :model="userStore.userInfo" label-width="100px" style="max-width:400px;margin-top:20px">
                <el-form-item label="学号"><el-input :model-value="userStore.userInfo?.username" disabled /></el-form-item>
                <el-form-item label="姓名"><el-input v-model="editForm.realName" /></el-form-item>
                <el-form-item label="手机号"><el-input v-model="editForm.phone" /></el-form-item>
                <el-form-item><el-button type="primary" @click="saveInfo">保存修改</el-button></el-form-item>
              </el-form>
            </div>

            <!-- 我的失物 -->
            <div v-if="activeMenu === 'my-lost'">
              <h3>我的失物 <el-button type="primary" size="small" @click="$router.push('/publish-lost')" style="margin-left:12px">+ 发布失物</el-button></h3>
              <el-table :data="myLost" style="margin-top:16px" empty-text="暂无发布">
                <el-table-column prop="goodsName" label="物品名" min-width="120" />
                <el-table-column prop="lostAddress" label="丢失地点" min-width="100" />
                <el-table-column prop="lostTime" label="丢失时间" min-width="120" />
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="statusMap[row.status]?.type" size="small">{{ fmtStatus(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="{ row }">
                    <el-button type="danger" size="small" @click="handleDelete(row, 'lost')">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 我的拾物 -->
            <div v-if="activeMenu === 'my-find'">
              <h3>我的拾物 <el-button type="success" size="small" @click="$router.push('/publish-find')" style="margin-left:12px">+ 发布拾物</el-button></h3>
              <el-table :data="myFind" style="margin-top:16px" empty-text="暂无发布">
                <el-table-column prop="goodsName" label="物品名" min-width="120" />
                <el-table-column prop="findAddress" label="捡到地点" min-width="100" />
                <el-table-column prop="findTime" label="捡到时间" min-width="120" />
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="statusMap[row.status]?.type" size="small">{{ fmtStatus(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="{ row }">
                    <el-button type="danger" size="small" @click="handleDelete(row, 'find')">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 我的认领 -->
            <div v-if="activeMenu === 'my-claims'">
              <h3>我的认领记录</h3>
              <el-table :data="myClaims" style="margin-top:16px" empty-text="暂无认领记录">
                <el-table-column label="认领描述" min-width="200">
                  <template #default="{ row }"><span style="font-size:13px">{{ row.applyDesc }}</span></template>
                </el-table-column>
                <el-table-column label="状态" width="120">
                  <template #default="{ row }">
                    <el-tag :type="row.checkStatus === 1 ? 'success' : row.checkStatus === 2 ? 'danger' : 'warning'" size="small">
                      {{ fmtCheckStatus(row.checkStatus) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="申请时间" width="160" />
              </el-table>
            </div>

            <!-- 收到的申请 -->
            <div v-if="activeMenu === 'received-claims'">
              <h3>收到的认领/线索申请</h3>
              <el-table :data="receivedClaims" style="margin-top:16px" empty-text="暂无收到的申请">
                <el-table-column prop="goodsName" label="相关物品" width="140" />
                <el-table-column label="申请人" width="100">
                  <template #default="{ row }">{{ row.applyUserName }}</template>
                </el-table-column>
                <el-table-column label="申请描述" min-width="200">
                  <template #default="{ row }"><span style="font-size:13px">{{ row.applyDesc }}</span></template>
                </el-table-column>
                <el-table-column label="类型" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.publishType === 1 ? 'danger' : 'success'" size="small">
                      {{ row.publishType === 1 ? '失物' : '拾物' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.checkStatus === 1 ? 'success' : row.checkStatus === 2 ? 'danger' : 'warning'" size="small">
                      {{ fmtCheckStatus(row.checkStatus) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="160">
                  <template #default="{ row }">
                    <el-button v-if="row.checkStatus === 0" type="success" size="small" @click="handleAuditClaim(row.id, 1)">通过</el-button>
                    <el-button v-if="row.checkStatus === 0" type="danger" size="small" @click="handleAuditClaim(row.id, 2)">驳回</el-button>
                    <span v-else style="font-size:12px;color:#c0c4cc">已处理</span>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="申请时间" width="160" />
              </el-table>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { getMyLostList, deleteLost } from '@/api/lostApi'
import { getMyFindList, deleteFind } from '@/api/findApi'
import { getClaimsByUser, getReceivedClaims, auditClaim } from '@/api/messageApi'
import { getStudentInfo, updateStudentInfo } from '@/api/userApi'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref(route.path.split('/').pop() || 'info')
const myLost = ref([])
const myFind = ref([])
const myClaims = ref([])
const receivedClaims = ref([])

const editForm = reactive({
  realName: userStore.userInfo?.realName || '',
  phone: userStore.userInfo?.phone || ''
})

const statusMap = { 0: { type: 'info' }, 1: { type: 'primary' }, 2: { type: 'danger' }, 3: { type: 'success' } }

function fmtStatus(s) {
  const map = { 0: '待审核', 1: '审核通过', 2: '已驳回', 3: '已认领完成' }
  return map[s] || '未知'
}
function fmtCheckStatus(s) {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[s] || '未知'
}

function handleMenuSelect(index) {
  activeMenu.value = index
  router.replace(`/user-center/${index}`)
  loadData(index)
}

async function loadData(menu) {
  const userId = userStore.userInfo?.id || 1
  if (!menu || menu === 'my-lost') {
    const res = await getMyLostList(userId)
    if (res.code === 200) {
      myLost.value = Array.isArray(res.data) ? res.data : (res.data.records || [])
    }
  }
  if (!menu || menu === 'my-find') {
    const res = await getMyFindList(userId)
    if (res.code === 200) {
      myFind.value = Array.isArray(res.data) ? res.data : (res.data.records || [])
    }
  }
  if (!menu || menu === 'my-claims') {
    const res = await getClaimsByUser(userId)
    if (res.code === 200) myClaims.value = res.data || []
  }
  if (!menu || menu === 'received-claims') {
    const res = await getReceivedClaims(userId)
    if (res.code === 200) receivedClaims.value = res.data || []
  }
}

async function handleAuditClaim(id, status) {
  const res = await auditClaim(id, status)
  if (res.code === 200) {
    ElMessage.success(res.msg)
    loadData('received-claims')
  }
}

async function handleDelete(row, type) {
  ElMessageBox.confirm(`确定删除"${row.goodsName}"吗？`, '提示').then(async () => {
    const api = type === 'lost' ? deleteLost : deleteFind
    const res = await api(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData(type === 'lost' ? 'my-lost' : 'my-find')
    }
  }).catch(() => {})
}

async function saveInfo() {
  const res = await updateStudentInfo(editForm)
  if (res.code === 200) {
    userStore.setUser({ ...userStore.userInfo, ...editForm })
    ElMessage.success('保存成功')
  }
}

onMounted(() => loadData(activeMenu.value))
</script>

<style scoped>
.center-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 40px;
}
.center-container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 10px;
}
.user-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  margin-bottom: 16px;
}
.user-card h3 { margin: 12px 0 4px; font-size: 18px; }
.user-id { font-size: 13px; color: #909399; margin-bottom: 4px; }
.user-phone { font-size: 13px; color: #909399; }
.side-menu { border-right: none; border-radius: 12px; overflow: hidden; }
.content-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  min-height: 400px;
}
.content-card h3 { font-size: 18px; margin-bottom: 8px; }
</style>
