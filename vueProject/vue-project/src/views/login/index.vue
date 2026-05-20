<script setup>
import { ref } from 'vue'
import {loginApi} from '@/api/login'
import { ElMessage } from 'element-plus'
import {useRouter} from 'vue-router'
const loginForm = ref({
  username: '',
  password: ''
})

const router = useRouter();
//登录
const login = async() => { 
    const result = await loginApi(loginForm.value)
    if(result.code === 1){
        //存储token
        localStorage.setItem('loginUser',JSON.stringify(result.data))
        //跳转首页
        router.push('/')

    }else{
        ElMessage.error(result.msg)
    }
}

//重置
const clear = () => { 
    loginForm.value = {username: '',password: ''}
}
</script>

<template>
    <div id="container">
        <div class="login-form">
            <el-form label-width="80px" > 
                <p class="title">智能学习辅助系统</p>
                <el-form-item label="用户名" prop="username">
                    <el-input v-model="loginForm.username"></el-input>
                </el-form-item>

                <el-form-item label="密码" prop="password">
                    <el-input v-model="loginForm.password" type="password"></el-input>
                </el-form-item>

                <el-form-item>
                    <el-button type="primary" @click="login">登录</el-button>
                    <el-button @click="clear">重置</el-button>
                </el-form-item>
            </el-form>
        </div>
    </div>
</template>

<style scoped>
#container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-form {
  width: 450px;
  padding: 40px 50px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease;
}

.login-form:hover {
  transform: translateY(-5px);
}

.title {
  text-align: center;
  font-size: 26px;
  font-weight: bold;
  color: #333;
  margin-bottom: 35px;
  letter-spacing: 2px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #555;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.3);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.5);
}

:deep(.el-form-item) {
  margin-bottom: 25px;
}

.button-group {
  display: flex;
  gap: 15px;
  width: 100%;
}

.button-group :deep(.el-button) {
  flex: 1;
  height: 42px;
  font-size: 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.button-group :deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: 600;
  letter-spacing: 1px;
}

.button-group :deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  transform: scale(1.02);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.button-group :deep(.el-button:not(.el-button--primary)) {
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
  font-weight: 500;
}

.button-group :deep(.el-button:not(.el-button--primary):hover) {
  background: #e8eaed;
  border-color: #c0c4cc;
  transform: scale(1.02);
}
</style>