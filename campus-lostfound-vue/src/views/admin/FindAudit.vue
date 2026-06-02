<template>
  <div>
    <h3 style="margin-bottom:16px">拾物信息审核</h3>
    <el-table :data="list" border stripe empty-text="暂无数据">
      <el-table-column type="index" label="#" width="50" />
      <el-table-column prop="goodsName" label="物品名称" min-width="120" />
      <el-table-column prop="userName" label="发布人" width="80" />
      <el-table-column prop="typeName" label="分类" width="80" />
      <el-table-column prop="findAddress" label="捡到地点" width="120" />
      <el-table-column prop="findTime" label="捡到时间" width="130" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'info' : row.status === 1 ? 'primary' : row.status === 2 ? 'danger' : 'success'" size="small">
            {{ fmtStatus(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="primary" size="small" @click="handleAudit(row.id, 1)">通过</el-button>
          <el-button v-if="row.status === 0" type="danger" size="small" @click="handleAudit(row.id, 2)">驳回</el-button>
          <span v-else style="font-size:12px;color:#c0c4cc">已处理</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getFindList } from '@/api/findApi'
import { auditFind } from '@/api/adminApi'
import { ElMessage } from 'element-plus'

const list = ref([])

function fmtStatus(s) {
  return { 0: '待审核', 1: '审核通过', 2: '已驳回', 3: '已认领完成' }[s] || '未知'
}

async function loadData() {
  const res = await getFindList()
  if (res.code === 200) list.value = (res.data.records || []).map(i => ({ ...i, statusText: fmtStatus(i.status) }))
}

async function handleAudit(id, status) {
  const res = await auditFind(id, status)
  if (res.code === 200) {
    ElMessage.success(res.msg)
    loadData()
  }
}

onMounted(loadData)
</script>
