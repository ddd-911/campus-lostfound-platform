<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
      <h3>物品分类管理</h3>
      <el-button type="primary" @click="showDialog = true; isEdit = false; editForm = {}">+ 新增分类</el-button>
    </div>
    <el-table :data="types" border stripe empty-text="暂无分类">
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="typeName" label="分类名称" min-width="200" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="editForm.typeName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="editForm.sort" :min="0" :max="99" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="submitForm">{{ isEdit ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getAllTypes, addType, updateType, deleteType } from '@/api/adminApi'
import { ElMessage } from 'element-plus'

const types = ref([])
const showDialog = ref(false)
const isEdit = ref(false)
const editForm = reactive({ typeName: '', sort: 0 })

async function loadData() {
  const res = await getAllTypes()
  if (res.code === 200) types.value = res.data || []
}

function openEdit(row) {
  isEdit.value = true
  editForm.typeName = row.typeName
  editForm.sort = row.sort
  editForm.id = row.id
  showDialog.value = true
}

async function submitForm() {
  if (!editForm.typeName.trim()) return ElMessage.warning('请输入分类名称')
  let res
  if (isEdit.value) {
    res = await updateType(editForm)
  } else {
    res = await addType(editForm)
  }
  if (res.code === 200) {
    ElMessage.success(res.msg)
    showDialog.value = false
    loadData()
  }
}

async function handleDelete(id) {
  const res = await deleteType(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  }
}

onMounted(loadData)
</script>
