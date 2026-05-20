<script setup>
import { ref, watch, onMounted } from 'vue'
import { queryPageApi, addApi, queryByIdApi, updateApi, deleteByIdApi } from '@/api/clazz'
import { queryAllApi as queryAllEmpApi } from '@/api/emp'
import { ElMessage, ElMessageBox } from 'element-plus'

const formTitle = ref('')
const dialogFormVisible = ref(false)
const clazz = ref({ name: '', room: '', beginDate: '', endDate: '', masterId: '', subject: '' })
const searchClazz = ref({ name: '', date: [], begin: '', end: '' })
const teachers = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(() => {
  search()
  loadTeachers()
})

// 加载班主任列表（查询全部员工做下拉）
const loadTeachers = async () => {
  const result = await queryAllEmpApi()
  if (result.code === 1) {
    teachers.value = result.data
  }
}

watch(() => searchClazz.value.date, (newValue) => {
  if (newValue && newValue.length === 2) {
    searchClazz.value.begin = newValue[0]
    searchClazz.value.end = newValue[1]
  } else {
    searchClazz.value.begin = ''
    searchClazz.value.end = ''
  }
})

const search = async () => {
  const result = await queryPageApi(
    searchClazz.value.name,
    searchClazz.value.begin,
    searchClazz.value.end,
    currentPage.value,
    pageSize.value
  )
  if (result.code === 1) {
    clazzList.value = result.data.rows
    total.value = result.data.total
  }
}

const handleSizeChange = () => search()
const handleCurrentChange = () => search()

const clazzList = ref([])

// 新增
const addClazz = () => {
  dialogFormVisible.value = true
  formTitle.value = '添加班级'
  clazz.value = { name: '', room: '', beginDate: '', endDate: '', masterId: '', subject: '' }
  if (clazzFormRef.value) clazzFormRef.value.resetFields()
}

// 编辑
const edit = async (id) => {
  formTitle.value = '编辑班级'
  if (clazzFormRef.value) clazzFormRef.value.resetFields()
  const result = await queryByIdApi(id)
  if (result.code === 1) {
    dialogFormVisible.value = true
    clazz.value = result.data
  }
}

// 删除
const delById = async (id) => {
  ElMessageBox.confirm('你确定删除该班级吗?', '警告', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      const result = await deleteByIdApi(id)
      if (result.code === 1) {
        ElMessage.success('删除成功')
        search()
      } else {
        ElMessage.error(result.msg)
      }
    })
    .catch(() => { ElMessage.info('删除取消') })
}

const clazzFormRef = ref()

const rules = ref({
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  room: [{ required: true, message: '请输入教室', trigger: 'blur' }],
  beginDate: [{ required: true, message: '请选择开课时间', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结课时间', trigger: 'change' }]
})

const save = async () => {
  if (!clazzFormRef.value) return
  clazzFormRef.value.validate(async (valid) => {
    if (valid) {
      let result
      if (clazz.value.id) {
        result = await updateApi(clazz.value)
      } else {
        result = await addApi(clazz.value)
      }
      if (result.code === 1) {
        ElMessage.success('保存成功')
        dialogFormVisible.value = false
        search()
        clazz.value = { name: '', room: '', beginDate: '', endDate: '', masterId: '', subject: '' }
      } else {
        ElMessage.error(result.msg)
      }
    } else {
      ElMessage.error('请填写正确的数据')
    }
  })
}

const clearSearch = () => {
  searchClazz.value = { name: '', date: [], begin: '', end: '' }
  search()
}
</script>

<template>
  <h1>班级管理</h1>

  <!-- 搜索栏 -->
  <div class="container">
    <el-form :inline="true" :model="searchClazz">
      <el-form-item label="班级名称">
        <el-input style="width: 180px" v-model="searchClazz.name" placeholder="请输入班级名称" clearable />
      </el-form-item>
      <el-form-item label="开课时间">
        <el-date-picker
          v-model="searchClazz.date"
          type="daterange"
          range-separator="到"
          start-placeholder="开始时间"
          end-placeholder="结束日期"
          style="width: 250px"
          value-format="YYYY-MM-DD"
          clearable
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="clearSearch">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 操作按钮 -->
  <div class="container">
    <el-button type="primary" @click="addClazz">+新增班级</el-button>
  </div>

  <!-- 表格 -->
  <div class="container">
    <el-table :data="clazzList" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="80" />
      <el-table-column prop="name" label="班级名称" width="180" />
      <el-table-column prop="room" label="教室" width="100" />
      <el-table-column prop="beginDate" label="开课时间" width="120" />
      <el-table-column prop="endDate" label="结课时间" width="120" />
      <el-table-column prop="masterName" label="班主任" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status==='已结课'" type="info">已结课</el-tag>
          <el-tag v-else-if="scope.row.status==='未开班'" type="warning">未开班</el-tag>
          <el-tag v-else type="success">在读中</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="最后操作时间" width="180" />
      <el-table-column label="操作">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)">编辑</el-button>
          <el-button type="danger" size="small" @click="delById(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!-- 分页 -->
  <div class="container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[5, 10, 20, 30, 40]"
      background
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>

  <!-- 添加/编辑对话框 -->
  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="550">
    <el-form :model="clazz" :rules="rules" ref="clazzFormRef" label-width="100px">
      <el-form-item label="班级名称" prop="name">
        <el-input v-model="clazz.name" autocomplete="off" />
      </el-form-item>
      <el-form-item label="教室" prop="room">
        <el-input v-model="clazz.room" autocomplete="off" />
      </el-form-item>
      <el-form-item label="开课时间" prop="beginDate">
        <el-date-picker v-model="clazz.beginDate" type="date" placeholder="请选择开课时间" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="结课时间" prop="endDate">
        <el-date-picker v-model="clazz.endDate" type="date" placeholder="请选择结课时间" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="班主任" prop="masterId">
        <el-select v-model="clazz.masterId" placeholder="请选择班主任" style="width: 100%">
          <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="学科" prop="subject">
        <el-input-number v-model="clazz.subject" :min="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.container {
  margin: 20px 10px;
}
</style>
