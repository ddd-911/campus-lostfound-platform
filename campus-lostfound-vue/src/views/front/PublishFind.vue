<template>
  <div class="publish-page" style="padding-top: 60px;">
    <div class="publish-container">
      <h2 class="page-title"><el-icon><CircleCheckFilled /></el-icon>发布拾物招领</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 600px; margin: 0 auto">
        <el-form-item label="物品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入物品名称" />
        </el-form-item>
        <el-form-item label="物品分类" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="t in types" :key="t.id" :label="t.typeName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="捡到地点" prop="findAddress">
          <el-select v-model="form.findAddress" placeholder="请选择或输入地点" allow-create filterable style="width: 100%">
            <el-option v-for="addr in addresses" :key="addr" :label="addr" :value="addr" />
          </el-select>
        </el-form-item>
        <el-form-item label="捡到时间" prop="findTime">
          <el-date-picker v-model="form.findTime" type="datetime" placeholder="选择捡到时间" format="YYYY-MM-DD HH:mm" style="width: 100%" />
        </el-form-item>
        <el-form-item label="物品描述" prop="goodsDesc">
          <el-input v-model="form.goodsDesc" type="textarea" :rows="4" placeholder="请详细描述物品特征，方便失主确认" />
        </el-form-item>
        <el-form-item label="图片上传">
          <el-upload action="#" :auto-upload="false" list-type="picture-card" :on-change="handleChange">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.contact" :value="userStore.userInfo?.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="success" size="large" @click="submitForm" :loading="submitting" style="width: 100%">提交发布</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { publishFind } from '@/api/findApi'
import { getGoodsTypes } from '@/api/messageApi'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const submitting = ref(false)

const addresses = ['图书馆', '第一食堂', '第二食堂', '操场', '教学楼A栋', '教学楼B栋', '宿舍区', '校门口', '实验楼']
const types = ref([])

const form = reactive({
  goodsName: '',
  typeId: '',
  findAddress: '',
  findTime: '',
  goodsDesc: '',
  contact: userStore.userInfo?.phone || ''
})

const rules = {
  goodsName: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  typeId: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  findAddress: [{ required: true, message: '请选择捡到地点', trigger: 'change' }],
  findTime: [{ required: true, message: '请选择捡到时间', trigger: 'change' }],
  goodsDesc: [{ required: true, message: '请描述物品特征', trigger: 'blur' }]
}

function handleChange(file) {
  console.log('Upload file:', file)
}

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const res = await publishFind({
      goodsName: form.goodsName,
      typeId: Number(form.typeId),
      findAddress: form.findAddress,
      findTime: form.findTime ? (form.findTime.toISOString ? form.findTime.toISOString() : form.findTime) : '',
      goodsDesc: form.goodsDesc,
      userId: userStore.userInfo?.id || 1
    })
    submitting.value = false
    if (res.code === 200) {
      ElMessage.success(res.msg)
      router.push('/index')
    } else {
      ElMessage.error(res.msg || '发布失败')
    }
  } catch (e) {
    submitting.value = false
    ElMessage.error('发布失败：' + (e.message || '网络错误'))
  }
}

onMounted(async () => {
  const res = await getGoodsTypes()
  if (res.code === 200) types.value = res.data || []
})
</script>

<style scoped>
.publish-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 40px;
}
.publish-container {
  max-width: 700px;
  margin: 20px auto;
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  margin-bottom: 24px;
  color: #303133;
}
</style>
