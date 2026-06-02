<template>
  <div>
    <h3 style="margin-bottom:16px">学生用户管理</h3>
    <el-table :data="users" border stripe empty-text="暂无用户">
      <el-table-column type="index" label="#" width="50" />
      <el-table-column prop="username" label="学号" width="120" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="createTime" label="注册时间" min-width="150" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-popconfirm title="确定删除该用户吗？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllUsers, deleteUser } from '@/api/adminApi'
import { ElMessage } from 'element-plus'

const users = ref([])

async function loadData() {
  const res = await getAllUsers()
  if (res.code === 200) users.value = res.data || []
}

async function handleDelete(id) {
  const res = await deleteUser(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  }
}

onMounted(loadData)
</script>
