<template>
  <div class="nav-bar">
    <el-menu :default-active="activeRoute" mode="horizontal" class="nav-menu">
      <div class="nav-logo">
        <el-icon :size="24" color="#409EFF"><School /></el-icon>
        <span class="logo-text">校园失物智能招领平台</span>
      </div>

      <el-menu-item index="/index" @click="$router.push('/index')">
        <el-icon><HomeFilled /></el-icon>首页
      </el-menu-item>
      <el-menu-item v-if="userStore.isLoggedIn" index="/publish-lost" @click="$router.push('/publish-lost')">
        <el-icon><CircleCloseFilled /></el-icon>发布失物
      </el-menu-item>
      <el-menu-item v-if="userStore.isLoggedIn" index="/publish-find" @click="$router.push('/publish-find')">
        <el-icon><CircleCheckFilled /></el-icon>发布拾物
      </el-menu-item>

      <div class="nav-right">
        <!-- 未登录：显示登录按钮 -->
        <template v-if="!userStore.isLoggedIn">
          <el-button type="primary" size="small" @click="showLoginDialog = true">登录</el-button>
          <el-button size="small" @click="showRegisterDialog = true" style="margin-left:8px">注册</el-button>
        </template>

        <!-- 已登录：显示用户下拉菜单 -->
        <el-dropdown v-else trigger="click" @command="handleCommand">
          <div class="user-info">
            <el-avatar :size="32" icon="UserFilled" style="background:#409EFF" />
            <span class="user-name">{{ userStore.userInfo?.realName }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="center">
                <el-icon><User /></el-icon>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-menu>

    <!-- 登录弹窗 -->
    <el-dialog v-model="showLoginDialog" title="学生登录" width="360px">
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="学号" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLoginDialog = false">取消</el-button>
        <el-button type="primary" @click="doLogin" :loading="loginLoading">登录</el-button>
      </template>
    </el-dialog>

    <!-- 注册弹窗 -->
    <el-dialog v-model="showRegisterDialog" title="学生注册" width="360px">
      <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef">
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="学号" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="密码" show-password />
        </el-form-item>
        <el-form-item prop="realName">
          <el-input v-model="registerForm.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input v-model="registerForm.phone" placeholder="手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegisterDialog = false">取消</el-button>
        <el-button type="success" @click="doRegister" :loading="registerLoading">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { ElMessageBox, ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { studentLogin, studentRegister } from '@/api/userApi'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeRoute = computed(() => route.path)

// 登录弹窗
const showLoginDialog = ref(false)
const loginLoading = ref(false)
const loginFormRef = ref(null)
const loginForm = reactive({ username: '2023001', password: '123456' })
const loginRules = {
  username: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 注册弹窗
const showRegisterDialog = ref(false)
const registerLoading = ref(false)
const registerFormRef = ref(null)
const registerForm = reactive({ username: '', password: '', realName: '', phone: '' })
const registerRules = {
  username: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

async function doLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  loginLoading.value = true
  const res = await studentLogin(loginForm)
  loginLoading.value = false
  if (res.code === 200) {
    userStore.setUser(res.data)
    ElMessage.success('登录成功')
    showLoginDialog.value = false
  } else {
    ElMessage.error(res.msg || '登录失败')
  }
}

async function doRegister() {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  registerLoading.value = true
  const res = await studentRegister(registerForm)
  registerLoading.value = false
  if (res.code === 200) {
    ElMessage.success('注册成功，请登录')
    showRegisterDialog.value = false
    showLoginDialog.value = true
    loginForm.username = registerForm.username
    loginForm.password = registerForm.password
  } else {
    ElMessage.error(res.msg || '注册失败')
  }
}

function handleCommand(command) {
  if (command === 'center') {
    router.push('/user-center')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确认退出登录吗？', '提示').then(() => {
      userStore.logout()
      ElMessage.success('已退出')
      router.go(0)
    }).catch(() => {})
  }
}
</script>

<style scoped>
.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.nav-menu {
  display: flex;
  align-items: center;
  padding: 0 20px;
  background: #fff;
}
.nav-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-right: 30px;
  cursor: pointer;
}
.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
  white-space: nowrap;
}
.nav-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 4px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 0 10px;
}
.user-name {
  font-size: 14px;
  color: #606266;
}
</style>
