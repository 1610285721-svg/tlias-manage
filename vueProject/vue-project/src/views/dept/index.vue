<script setup>
import { ref ,onMounted } from 'vue'
//import axios from 'axios';
import {queryAllApi,addApi,queryByIdApi,updateApi,deleteByIdApi} from '@/api/dept'
import { ElMessage,ElMessageBox } from 'element-plus'
const formTitle = ref('') // ← 添加并初始化 formTitle

onMounted(()=>{
    search();
})



const deptList = ref([]);

const dialogFormVisible = ref(false);
const dept = ref({name:''});
const search = async ()=>{
    // const result = await axios.get('/depts');
    // if(result.data.code == 1){
    //     deptList.value = result.data.data;
    // }

    const result = await queryAllApi();
    if(result.code == 1){
        deptList.value = result.data;
    }
}

const save = async ()=>{

    if(!deptFormRef.value)return;
    deptFormRef.value.validate(async (valid)=>{
        if(valid){
            let result;
            if(dept.value.id){
                result = await updateApi(dept.value);
            }else{
                result = await addApi(dept.value);

            }

            if(result.code == 1){
                ElMessage.success('保存成功');
                dialogFormVisible.value = false;
                search();
                dept.value = {name:''};
                }else{
                ElMessage.error(result.message);
            }
        }else{
            ElMessage.error('请填写正确的数据');
        }
    });

    

}

const rules = ref({
  name: [
    { required: true, message: '这是必填项', trigger: 'blur' },
    { min: 2, max: 10, message: '在2到10个字符', trigger: 'blur' },
  ]})

const addDept = ()=>{
    dialogFormVisible.value = true;
    formTitle.value = '添加部门';
    dept.value = {name:''};
    if(deptFormRef.value)deptFormRef.value.resetFields();
}
const deptFormRef = ref();

//编辑
const edit= async(id)=>{
    
    formTitle.value = '编辑部门';
    if(deptFormRef.value)deptFormRef.value.resetFields();
    const result = await queryByIdApi(id);
    if(result.code){
        dialogFormVisible.value = true;
        dept.value = result.data;
    }
}

//删除
const delById = async (id)=>{
    ElMessageBox.confirm(
    '你确定删除该部门吗?',
    '警告',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async() => {
        const result = await deleteByIdApi(id);
        if(result.code == 1){
            search();
            ElMessage({
                type: 'success',
                message: '删除成功',
            });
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

</script>

<template>
        <h1>部门管理</h1>
    <div class="container">
        <el-button type="primary" @click="addDept">+新增部门</el-button>
    </div>
    <div class="container">
        <el-table :data="deptList" height=100% style="width: 100%">
            <el-table-column type="index" label="序号" width="100" />
            <el-table-column prop="name" label="部门名称" width="200" />
            <el-table-column prop="updateTime" label="最后操作时间" width="300" />
            <el-table-column label="操作" width="180">
                <template #default="scope">
                    <el-button type="danger" size="small" @click="edit(scope.row.id)">编辑</el-button>
                    <el-button type="danger" size="small"@click="delById(scope.row.id)">删除</el-button>
                </template>
            </el-table-column>
            
        </el-table>
    </div>

    <el-dialog v-model="dialogFormVisible" :title="formTitle" width="500">
        <!-- 表单区域 -->
        <el-form :model="dept"  :rules="rules" ref="deptFormRef">
        <el-form-item label="部门名称"  label-width="100px" prop="name">
            <el-input v-model="dept.name" autocomplete="off" />
        </el-form-item>
        </el-form>
        <!-- 按钮区域 -->
        <template #footer>
        <div class="dialog-footer">
            <el-button @click="dialogFormVisible = false">取消</el-button>
            <el-button type="primary" @click="save">
            确定
            </el-button>
        </div>
        </template>
    </el-dialog>
    
</template>

<style scoped>
.container{
    margin: 20px 10px;
}
</style>