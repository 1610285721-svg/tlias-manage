<script setup>
import { ref, onMounted } from 'vue'
import { queryPageApi, addApi, queryByIdApi, updateApi, deleteApi, violationApi } from '@/api/student'
import { queryAllApi as queryAllClazzApi } from '@/api/clazz'
import { ElMessage, ElMessageBox } from 'element-plus'

const formTitle = ref('')
const dialogFormVisible = ref(false)
const violationDialogVisible = ref(false)
const violationId = ref(null)
const violationScore = ref(0)

const searchStu = ref({ name: '', degree: '', clazzId: '' })
const clazzList = ref([])

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(() => {
  search()
  loadClazzList()
})

const loadClazzList = async () => {
  const result = await queryAllClazzApi()
  if (result.code === 1) {
    clazzList.value = result.data
  }
}

const degrees = ref([
  { name: '初中', value: 1 },
  { name: '高中', value: 2 },
  { name: '大专', value: 3 },
  { name: '本科', value: 4 },
  { name: '硕士', value: 5 },
  { name: '博士', value: 6 }
])

const search = async () => {
  const result = await queryPageApi(
    searchStu.value.name,
    searchStu.value.degree,
    searchStu.value.clazzId,
    currentPage.value,
    pageSize.value
  )
  if (result.code === 1) {
    stuList.value = result.data.rows
    total.value = result.data.total
  }
}

const handleSizeChange = () => search()
const handleCurrentChange = () => search()

const stuList = ref([])

const addStu = () => {
  dialogFormVisible.value = true
  formTitle.value = '添加学员'
  student.value = {
    name: '', no: '', gender: '', phone: '', idCard: '', isCollege: 0,
    address: '', degree: '', graduationDate: '', clazzId: ''
  }
  if (stuFormRef.value) stuFormRef.value.resetFields()
}

const edit = async (id) => {
  formTitle.value = '编辑学员'
  if (stuFormRef.value) stuFormRef.value.resetFields()
  const result = await queryByIdApi(id)
  if (result.code === 1) {
    dialogFormVisible.value = true
    student.value = result.data
  }
}

const delByIds = async () => {
  if (!selectedIds.value || selectedIds.value.length === 0) {
    ElMessage.error('请选择要删除的记录')
    return
  }
  ElMessageBox.confirm('你确定删除选中的学员吗?', '警告', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      const result = await deleteApi(selectedIds.value.join(','))
      if (result.code === 1) {
        ElMessage.success('删除成功')
        search()
      } else {
        ElMessage.error(result.msg)
      }
    })
    .catch(() => { ElMessage.info('删除取消') })
}

const selectedIds = ref([])

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const student = ref({
  name: '', no: '', gender: '', phone: '', idCard: '', isCollege: 0,
  address: '', degree: '', graduationDate: '', clazzId: ''
})

const stuFormRef = ref()

const rules = ref({
  name: [{ required: true, message: '请输入学员姓名', trigger: 'blur' }],
  no: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
  clazzId: [{ required: true, message: '请选择班级', trigger: 'change' }]
})

const save = async () => {
  if (!stuFormRef.value) return
  stuFormRef.value.validate(async (valid) => {
    if (valid) {
      let result
      if (student.value.id) {
        result = await updateApi(student.value)
      } else {
        result = await addApi(student.value)
      }
      if (result.code === 1) {
        ElMessage.success('保存成功')
        dialogFormVisible.value = false
        search()
      } else {
        ElMessage.error(result.msg)
      }
    } else {
      ElMessage.error('请填写正确的数据')
    }
  })
}

// 违纪处理
const openViolation = (id) => {
  violationId.value = id
  violationScore.value = 0
  violationDialogVisible.value = true
}

const doViolation = async () => {
  const result = await violationApi(violationId.value, violationScore.value)
  if (result.code === 1) {
    ElMessage.success('违纪处理完成')
    violationDialogVisible.value = false
    search()
  } else {
    ElMessage.error(result.msg)
  }
}

const clearSearch = () => {
  searchStu.value = { name: '', degree: '', clazzId: '' }
  search()
}
</script>

<template>
  <h1>学员管理</h1>

  <!-- 搜索栏 -->
  <div class="container">
    <el-form :inline="true" :model="searchStu">
      <el-form-item label="姓名">
        <el-input style="width: 150px" v-model="searchStu.name" placeholder="请输入学员姓名" clearable />
      </el-form-item>
      <el-form-item label="学历">
        <el-select v-model="searchStu.degree" placeholder="请选择学历" clearable style="width: 120px">
          <el-option v-for="d in degrees" :key="d.value" :label="d.name" :value="d.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="班级">
        <el-select v-model="searchStu.clazzId" placeholder="请选择班级" clearable style="width: 180px">
          <el-option v-for="c in clazzList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="clearSearch">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 操作按钮 -->
  <div class="container">
    <el-button type="primary" @click="addStu">+新增学员</el-button>
    <el-button type="danger" @click="delByIds">批量删除</el-button>
  </div>

  <!-- 表格 -->
  <div class="container">
    <el-table :data="stuList" border stripe style="width: 100%" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="no" label="学号" width="120" />
      <el-table-column label="性别" width="60">
        <template #default="scope">{{ scope.row.gender === 1 ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="学历" width="80">
        <template #default="scope">
          <span v-if="scope.row.degree === 1">初中</span>
          <span v-else-if="scope.row.degree === 2">高中</span>
          <span v-else-if="scope.row.degree === 3">大专</span>
          <span v-else-if="scope.row.degree === 4">本科</span>
          <span v-else-if="scope.row.degree === 5">硕士</span>
          <span v-else-if="scope.row.degree === 6">博士</span>
        </template>
      </el-table-column>
      <el-table-column prop="clazzName" label="班级" width="140" />
      <el-table-column prop="violationCount" label="违纪次数" width="80" />
      <el-table-column prop="violationScore" label="违纪扣分" width="80" />
      <el-table-column prop="updateTime" label="最后操作时间" width="180" />
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)">编辑</el-button>
          <el-button type="warning" size="small" @click="openViolation(scope.row.id)">违纪</el-button>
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
  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="650">
    <el-form :model="student" :rules="rules" ref="stuFormRef" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="student.name" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="学号" prop="no">
            <el-input v-model="student.no" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="student.gender" style="width: 100%">
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="student.phone" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="student.idCard" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否院校">
            <el-radio-group v-model="student.isCollege">
              <el-radio :value="1">是</el-radio>
              <el-radio :value="0">否</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="学历">
            <el-select v-model="student.degree" style="width: 100%">
              <el-option v-for="d in degrees" :key="d.value" :label="d.name" :value="d.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="毕业时间">
            <el-date-picker v-model="student.graduationDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="班级" prop="clazzId">
            <el-select v-model="student.clazzId" style="width: 100%">
              <el-option v-for="c in clazzList" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系地址">
            <el-input v-model="student.address" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 违纪处理对话框 -->
  <el-dialog v-model="violationDialogVisible" title="违纪处理" width="400">
    <el-form label-width="100px">
      <el-form-item label="扣分">
        <el-input-number v-model="violationScore" :min="1" :max="100" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="violationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doViolation">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.container {
  margin: 20px 10px;
}
</style>
