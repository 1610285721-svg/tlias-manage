<script setup>
import { ref ,watch,onMounted} from 'vue'
import {queryPageApi,addApi,queryInfoApi,updateApi,deleteApi} from '@/api/emp.js'
import {queryAllApi as queryAllDeptApi} from '@/api/dept.js'
import { ElMessage,ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
const searchEmp = ref({name:'',gender:'',date:[],begin:'',end:''})

const fileList = ref([])

const token = ref('')

const jobs=ref([
    {name:'班主任',value:1},
    {name:'讲师',value:2},
    {name:'学工主管',value:3},
    {name:'教研主管',value:4},
    {name:'咨询师',value:5},
    {name:'其他',value:6},
])

const genders = ref([
    {name:'男',value:1},
    {name:'女',value:2}
])

const addExprItem = () =>{
    employee.value.exprList.push({company:'',job:'',begin:'',end:'',exprDate:[]})
}

// 删除工作经历
const delExprItem = (index)=>{
  employee.value.exprList.splice(index,1)
}

//部门列表数据
const depts = ref([])
watch(()=>searchEmp.value.date,(newValue,oldValue)=>{
    if(newValue.length==2){
        searchEmp.value.begin = newValue[0]
        searchEmp.value.end = newValue[1]
    }else{
        searchEmp.value.begin = ''
        searchEmp.value.end = ''
    }
})
//钩子函数
onMounted(()=>{
    search();
    queryAllApiDepts();
    getToken();

})


//获取token
const getToken = async()=>{
  const loginUser = JSON.parse(localStorage.getItem('loginUser'))
  if(loginUser && loginUser.token ){
    token.value = loginUser.token
  }
}



//查询所有部门
const queryAllApiDepts = async () => { 
    const result = await queryAllDeptApi();
    if(result.code==1){
        depts.value = result.data
    }
}

const clear = () => { 
    searchEmp.value = {name:'',gender:'',date:''}
    search();
}

// 编辑员工信息
const edit = async (id) => { 
  const result = await queryInfoApi(id);
  if(result.code==1){
      dialogVisible.value = true
      dialogTitle.value = '编辑员工'
      employee.value = result.data
    //对工作经历进行处理
    let exprList = employee.value.exprList
    if(exprList&&exprList.length>0){
        exprList.forEach((expr)=>{ 
            expr.exprDate = [expr.begin,expr.end]
        })  
    }
  }
}
//修改员工资料校验标准
// 员工表单校验规则
const rules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度应在2到20个字符之间', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度应在2到10个字符之间', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    // 修正了原正则的语法错误，这是国内手机号通用校验规则
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
})
// 查询员工列表
const search = async () => { 
    const result = await queryPageApi(
                                    searchEmp.value.name
                                    ,searchEmp.value.gender
                                    ,searchEmp.value.begin
                                    ,searchEmp.value.end
                                    ,currentPage4.value
                                    ,pageSize4.value 

                                    )
    if(result.code==1){ 
        empList.value = result.data.rows;
        total.value = result.data.total;
    }
}
const handleSizeChange = (val) => {
  search();
}
const handleCurrentChange = (val) => {
  search();
}

const currentPage4 = ref(1)
const pageSize4 = ref(10)
const background = ref(true)
const disabled = ref(false)
const total = ref(0)

const empList = ref([])
const employee = ref({
    username:'',
    name:'',
    gender:'',
    phone:'',
    job:'',
    salary:'',
    deptId:'',
    entryDate:'',
    image:'',
    exprList:[]
})
 //删除员工
 const deleteById = (id) =>{
  ElMessageBox.confirm(
    '你确定删除该员工吗?',
    '警告',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async() => {
        const result = await deleteApi(id);
        if(result.code == 1){
            
            ElMessage({
                type: 'success',
                message: '删除成功',
            });
            search();
        }else{
            ElMessage.error(result.message);
        }
      
    })
    .catch(() => {
      ElMessage({
        type: 'info',
        message: '删除取消',
      })
    })
 }

 //记录勾选员工的id
 const selectedIds = ref([]);

//勾选时候触发
const handleSelectionChange = (selection)=>{
  selectedIds.value = selection.map(item=>{
    return item.id;
  })
}

// 添加员工
const save = async () =>{

  
  if(!empFormRef.value)return;
    empFormRef.value.validate(async (valid)=>{
        if(valid){
          
          let result;
          if(employee.value.id){//修改
            result = await updateApi(employee.value);
          }else{//新增
            result = await addApi(employee.value);
          }



            if(result.code==1){
              ElMessage.success('保存成功')
              dialogVisible.value = false
              search()
            }else{
              ElMessage.error(result.msg)
            }
        
        }else{
            ElMessage.error('请填写正确的数据');
        }

  
  })
}

// 表单的引用
const empFormRef = ref();

// 侦听 employee 员工对象中的工作经历信息
watch(()=>employee.value.exprList,(newValue,oldValue)=>{ 
  if(employee.value.exprList&& employee.value.exprList.length>0){
    employee.value.exprList.forEach((expr)=>{ 
      expr.begin = expr.exprDate[0]
      expr.end = expr.exprDate[1]
    })  
  }
},{deep:true})


//控制弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('')

//图片上传后触发
const handleAvatarSuccess = (response)=>{
    employee.value.image = response.data
}
//文件上传之前触发
const beforeAvatarUpload = (rawFile)=>{
    if(rawFile.type !== 'image/jpeg'&&rawFile.type !== 'image/png'){
        ElMessage.error('请上传jpg或者png格式的图片')
        return false
    }else if(rawFile.size>1024*1024*10){
        ElMessage.error('图片不能大于10M')
        return false
    }
    return true
    
}




// 增加员工
const addEmp = () => { 
    dialogVisible.value = true
    dialogTitle.value = ref('新增员工')
    
    employee.value = {username:'',name:'',gender:'',phone:'',job:'',salary:'',deptId:'',entryDate:'',image:'',exprList:[]}
    if(empFormRef.value) empFormRef.value.resetFields()
}

//批量删除
const deleteByIds = async () =>{ 
  ElMessageBox.confirm(
    '你确定删除该员工吗?',
    '警告',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async() => {
      if(selectedIds.value&&selectedIds.value.length>0){
        const result = await deleteApi(selectedIds.value);
        if(result.code == 1){
            
            ElMessage({
                type: 'success',
                message: '删除成功',
            });
            search();
        }else{
            ElMessage.error(result.message);
        }
      }else{
        ElMessage.error('请选择要删除的记录')
      }
        
      
    })
    .catch(() => {
      ElMessage({
        type: 'info',
        message: '删除取消',
      })
    })
}

</script>

<template>
    <h1>员工管理</h1>
    <!-- 搜索栏 -->
     <div class="container">
            <el-form :inline="true" :model="searchEmp" class="demo-form-inline">
                <el-form-item label="姓名">
                <el-input style="width: 150px" v-model="searchEmp.name" placeholder="请输入员工姓名" clearable />
                </el-form-item>
                <el-form-item label="性别">
                <el-select
                    v-model="searchEmp.gender"
                    placeholder="请选择性别"
                    clearable
                    style="width: 100px"

                >
                    <el-option label="男" value="1" />
                    <el-option label="女" value="2" />
                </el-select>
                </el-form-item>
                <el-form-item label="入职时间">
                <el-date-picker
                    v-model="searchEmp.date"
                    type="daterange"
                    range-separator="到"
                    start-placeholder="开始时间"
                    end-placeholder="结束日期"
                    :size="size"
                    style="width: 250px"
                    value-format="YYYY-MM-DD"
                    clearable
                />
                </el-form-item>
                <el-form-item>
                <el-button type="primary" @click="search">查询</el-button>
                <el-button type="primary" @click="clear">清空</el-button>
                </el-form-item>
            </el-form>
     </div>


     <!-- 功能按钮 -->
      <div class="container">
        <el-button type="primary" @click="addEmp">添加员工</el-button>
        <el-button type="danger"@click="deleteByIds">批量删除</el-button>
     </div>

     <!-- 表格 -->
      <div class="container">
        <el-table :data="empList" border stripe width="100%" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="50" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column  label="性别" width="80" >
                <template #default="scope"> 
                    {{ scope.row.gender==1?'男':'女' }}
                </template>
            </el-table-column>
            <el-table-column  label="头像" width="50">
                <template #default="scope"> 
                     <img :src="scope.row.image" height="50" width="50">
                </template>
            </el-table-column>
            <el-table-column prop="deptName" label="所属部门" width="120" />
            <el-table-column label="职位" width="100" >
                <template #default="scope"> 
                    <!-- 1班主任 2讲师 3学工主管 4教研主管 5咨询师 -->
                     <!-- 用span v-if这些标签 -->
                      <span v-if="scope.row.job==1">班主任</span>
                      <span v-else-if="scope.row.job==2">讲师</span>
                      <span v-else-if="scope.row.job==3">学工主管</span>
                      <span v-else-if="scope.row.job==4">教研主管</span>
                      <span v-else-if="scope.row.job==5">咨询师</span>
                      <span v-else>其他</span>


                </template>
            
            </el-table-column>
            <el-table-column prop="entryDate" label="入职日期" width="180" />
            <el-table-column prop="updateTime" label="最后操作时间" width="180" />
            <el-table-column  label="操作"  >
                <template #default="scope">
                    <el-button type="danger" size="small" @click="edit(scope.row.id)">编辑</el-button>
                    <el-button type="danger" size="small"@click="deleteById(scope.row.id)">删除</el-button>
                </template>
            </el-table-column>
            
        </el-table>
      </div>

    <div class="container">
        <div class="demonstration">All combined</div>
        <el-pagination
        v-model:current-page="currentPage4"
        v-model:page-size="pageSize4"
        :page-sizes="[5,10, 20, 30, 40]"
        :disabled="disabled"
        :background="background"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        />
    </div>
<!-- 添加/修改员工信息对话框 -->
    <div class="container">
      
        <el-dialog v-model="dialogVisible" :title="dialogTitle" >
          {{employee}}
          <el-form :model="employee" label-width="80px" :rules="rules" ref="empFormRef">
      <!-- 基本信息 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="employee.username" placeholder="请输入员工用户名，2-20个字"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="employee.name" placeholder="请输入员工姓名，2-10个字"></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="employee.gender" placeholder="请选择">
              <el-option v-for="g in genders" :key="g.value" :label="g.name" :value=g.value></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="employee.phone" placeholder="请输入员工手机号"></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="职位">
            <el-select v-model="employee.job" placeholder="请选择">
                <el-option v-for="j in jobs" :key="j.value" :label="j.name" :value="j.value"></el-option>
                
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="薪资">
            <el-input v-model="employee.salary" placeholder="请输入员工薪资"></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="所属部门">
            <el-select v-model="employee.deptId" placeholder="请选择">
              <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id"></el-option>

            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入职日期">
            <el-date-picker v-model="employee.entryDate" type="date" placeholder="请选择入职日期"></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="头像">
            <el-upload
              action="/api/upload"
              :on-success="handleAvatarSuccess"
              :headers="{'token':token}"
              :before-upload="beforeAvatarUpload"
              class="avatar-uploader"
              :file-list="fileList"
              :show-file-list="false"
            >
              <img v-if="employee.image" :src="employee.image" class="avatar" />
              <el-icon v-else class="el-icon-plus""><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 工作经历部分 -->
<el-divider content-position="left">工作经历</el-divider>

<!-- 添加工作经历按钮 -->
<el-button type="primary" link @click="addExprItem">+ 添加工作经历</el-button>

<!-- 工作经历列表，用统一的 gutter 和列宽 -->
<el-row :gutter="10" v-for="(expr, index) in employee.exprList" :key="index" style="margin-top:10px; align-items: center;">
    <!-- 时间：占 9 份宽度 -->
    <el-col :span="9">
      <el-form-item size="small" label="时间" label-width="40px">
        <el-date-picker
          v-model="expr.exprDate"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width:100%"
          value-format="YYYY-MM-DD"
        ></el-date-picker>
      </el-form-item>
    </el-col>

    <!-- 公司：占 6 份宽度 -->
    <el-col :span="6">
      <el-form-item size="small" label="公司" label-width="40px">
        <el-input v-model="expr.company" placeholder="公司名称"></el-input>
      </el-form-item>
    </el-col>

    <!-- 职位：占 6 份宽度 -->
    <el-col :span="6">
      <el-form-item size="small" label="职位" label-width="40px">
        <el-input v-model="expr.job" placeholder="职位"></el-input>
      </el-form-item>
    </el-col>

    <!-- 删除按钮：占 3 份宽度，和其他列在同一行 -->
    <el-col :span="3">
      <el-form-item>
        <el-button type="danger" @click="delExprItem(index)">删除</el-button>
      </el-form-item>
    </el-col>
  </el-row>
      
    </el-form>

    

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </span>
    </template>
  </el-dialog>
    </div>



</template>

<style scoped>
.container{
    margin-top: 20px;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 100px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
}
</style>