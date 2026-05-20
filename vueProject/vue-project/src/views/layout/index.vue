<script setup>
import { ref ,onMounted} from 'vue';
import router from '@/router';
import { ElMessage,ElMessageBox } from 'element-plus';

//当前登录的员工
const loginName = ref('');

onMounted(()=>{
    const loginUser = JSON.parse(localStorage.getItem('loginUser'));

    if(loginUser && loginUser.name ){ 
        loginName.value = loginUser.name
    }
})

//退出登录
const logout = async()=>{ 
    //弹出确认框
    ElMessageBox.confirm(
    '你确定退出登录吗?',
    '警告',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      ElMessage({
        type: 'success',
        message: '退出登录成功',
      })
      localStorage.removeItem('loginUser')
      router.push('/login')
    })
}

</script>

<template> 
    <div class="common-layout">
        <el-container> 
            <el-header class="header">
                <span class="title">智能学习辅助系统</span>
                <span class="right_tool">
                    <a href="">
                        <el-icon><Editpen /></el-icon>修改密码  |

                    </a>
                    <a href="javascirp:void(0)" @click="logout">
                        <el-icon><SwitchButton /></el-icon>退出登录[{{ loginName }}]
                    </a>

                </span>
            </el-header>
            <el-container>
                <el-aside class="aside" width="200px">
                    <el-menu router>
                        <el-menu-item index="/index">
                            <el-icon><Position /></el-icon>首页
                        </el-menu-item>

                        <el-sub-menu index="/manage">
                            <template #title>
                            <el-icon><HomeFilled /></el-icon>班级学员管理
                            </template>
                            <el-menu-item index="/clazz"><el-icon><House /></el-icon>班级管理</el-menu-item>
                            <el-menu-item index="/stu"><el-icon><UserFilled /></el-icon>学员管理</el-menu-item>
                            
                            
                        </el-sub-menu>

                        <el-sub-menu index="/system">
                            <template #title>
                            <el-icon><HomeFilled /></el-icon>数据统计管理
                            </template>
                            <el-menu-item index="/dept"><el-icon><House /></el-icon>部门管理</el-menu-item>
                            <el-menu-item index="/emp"><el-icon><UserFilled /></el-icon>员工信息管理</el-menu-item>
                            
                            
                        </el-sub-menu>

                        <el-sub-menu index="/report">
                            <template #title>
                            <el-icon><HomeFilled /></el-icon>数据统计管理
                            </template>
                            <el-menu-item index="/empReport"><el-icon><House /></el-icon>员工信息统计</el-menu-item>
                            <el-menu-item index="/stuReport"><el-icon><UserFilled /></el-icon>学员信息统计</el-menu-item>
                            
                            
                        </el-sub-menu>
            
                    </el-menu>
                </el-aside> 
                <el-main class="main"> 
                    <router-view></router-view>
                </el-main>
            </el-container>
        </el-container>

    </div>

</template>

<style scoped>
/* 设置整个布局容器的高度为视口高度（100% 屏幕高度），确保页面占满屏幕 */
.common-layout {
  height: 100vh;
}

/* 头部区域样式：设置背景渐变色、文字颜色、内边距，并使用 Flex 布局对齐内容 */
.header {
  /* 背景色：从蓝色到绿色的水平渐变，营造现代感标题栏 */
  background: linear-gradient(to right, #007bff, #28a745);
  
  /* 文字颜色设为白色，与渐变背景形成对比 */
  color: white;
  
  /* 内边距：上下 10px，左右 20px，让内容不贴边 */
  padding: 10px 20px;
  
  /* 使用 Flex 布局，使内部元素横向排列 */
  display: flex;
  
  /* 水平方向两端对齐：标题在左，操作按钮在右 */
  justify-content: space-between;
  
  /* 垂直方向居中对齐：确保文字和图标垂直居中 */
  align-items: center;
}

/* 标题文字样式：加大字号、加粗，突出显示系统名称 */
.title { 
  font-size: 1.2rem;    /* 字号为 1.2 倍默认大小 */
  font-weight: bold;    /* 加粗字体 */
}

/* 右侧工具栏链接样式：统一设置颜色、去下划线、增加间距 */
.right_tool a {
  /* 链接文字颜色为白色，与背景协调 */
  color: white;
  
  /* 移除默认下划线 */
  text-decoration: none;
  
  /* 左侧留出 20px 间距，避免按钮紧挨着 */
  margin-left: 20px;
}

/* 鼠标悬停时的效果：添加下划线提示可点击 */
.right_tool a:hover {
  text-decoration: underline;
}

/* 左侧菜单栏样式：设置背景色和右边框，区分主内容区 */
.aside {
  /* 浅灰色背景，提升可读性 */

  
  /* 右侧添加细边框，视觉上分隔左侧和右侧区域 */
  border-right: 3px solid #ddd;
}

/* 主要内容区域样式：设置白色背景，保持简洁清晰 */

</style>