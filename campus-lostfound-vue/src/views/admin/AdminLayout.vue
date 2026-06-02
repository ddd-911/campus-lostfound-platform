<template>
  <div class="admin-layout">
    <div class="admin-sidebar">
      <div class="sidebar-header">
        <el-icon :size="28" color="#fff"><School /></el-icon>
        <span>后台管理</span>
      </div>
      <el-menu :default-active="activeRoute" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon>数据统计</el-menu-item>
        <el-menu-item index="/admin/lost-audit"><el-icon><CircleCloseFilled /></el-icon>失物审核</el-menu-item>
        <el-menu-item index="/admin/find-audit"><el-icon><CircleCheckFilled /></el-icon>拾物审核</el-menu-item>
        <el-menu-item index="/admin/user-manage"><el-icon><User /></el-icon>用户管理</el-menu-item>
        <el-menu-item index="/admin/type-manage"><el-icon><Collection /></el-icon>分类管理</el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button text style="color:#bfcbd9;width:100%" @click="doLogout">
          <el-icon><SwitchButton /></el-icon> 退出登录
        </el-button>
      </div>
    </div>
    <div class="admin-main">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '@/store'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()
const activeRoute = computed(() => route.path)

function doLogout() {
  ElMessageBox.confirm('确认退出登录？', '提示').then(() => {
    adminStore.logout()
    ElMessage.success('已退出')
    router.push('/admin/login')
  }).catch(() => {})
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
}
.admin-sidebar {
  width: 220px;
  background: #304156;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
}
.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.admin-sidebar .el-menu { border-right: none; flex: 1; }
.sidebar-footer {
  border-top: 1px solid rgba(255,255,255,0.1);
  padding: 12px;
}
.admin-main {
  margin-left: 220px;
  flex: 1;
  background: #f0f2f5;
  padding: 20px;
  min-height: 100vh;
}
.admin-main > :deep(.el-card) {
  background: #fff;
  border-radius: 8px;
}
</style>
