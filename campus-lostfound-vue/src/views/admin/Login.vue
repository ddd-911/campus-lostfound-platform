<template>
  <div class="admin-login-page">
    <div class="login-box">
      <div class="login-header">
        <el-icon :size="40" color="#409EFF"><School /></el-icon>
        <h2>校园失物招领平台</h2>
        <p>管理员后台登录</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" size="large">
        <el-form-item prop="adminName">
          <el-input v-model="form.adminName" placeholder="管理员账号" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="doLogin" :loading="loading" style="width:100%">登录</el-button>
        </el-form-item>
      </el-form>
      <div class="login-tip">
        <el-button link type="primary" @click="$router.push('/index')">← 返回前台首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminStore } from '@/store'
import { adminLogin } from '@/api/adminApi'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const adminStore = useAdminStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ adminName: 'admin', password: '123456' })
const rules = {
  adminName: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function doLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  const res = await adminLogin(form)
  loading.value = false
  if (res.code === 200) {
    adminStore.setAdmin(res.data)
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } else {
    ElMessage.error(res.msg)
  }
}
</script>

<style scoped>
.admin-login-page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-box {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 400px;
  box-shadow: 0 10px 40px rgba(0,0,0,0.15);
}
.login-header {
  text-align: center;
  margin-bottom: 30px;
}
.login-header h2 { font-size: 20px; margin: 8px 0 4px; color: #303133; }
.login-header p { font-size: 14px; color: #909399; }
.login-tip { text-align: center; margin-top: 12px; }
</style>
