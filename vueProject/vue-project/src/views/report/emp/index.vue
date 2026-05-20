<script setup>
import { ref, onMounted } from 'vue'
import { getEmpGenderDataApi, getEmpJobDataApi } from '@/api/report'

const genderData = ref([])
const jobData = ref({ jobList: [], dataList: [] })

onMounted(() => {
  loadGenderData()
  loadJobData()
})

const loadGenderData = async () => {
  const result = await getEmpGenderDataApi()
  if (result.code === 1) {
    genderData.value = result.data
  }
}

const loadJobData = async () => {
  const result = await getEmpJobDataApi()
  if (result.code === 1) {
    jobData.value = result.data
  }
}
</script>

<template>
  <h1>员工信息统计</h1>

  <!-- 员工性别统计 -->
  <div class="container">
    <el-card>
      <template #header>
        <span style="font-weight: bold; font-size: 16px;">员工性别统计</span>
      </template>
      <el-table :data="genderData" border stripe style="width: 400px">
        <el-table-column prop="name" label="性别" width="200" />
        <el-table-column prop="value" label="人数" width="200" />
      </el-table>
    </el-card>
  </div>

  <!-- 员工职位人数统计 -->
  <div class="container">
    <el-card>
      <template #header>
        <span style="font-weight: bold; font-size: 16px;">员工职位人数统计</span>
      </template>
      <el-table :data="jobData.jobList.map((job, idx) => ({ job, count: jobData.dataList[idx] }))" border stripe style="width: 400px">
        <el-table-column prop="job" label="职位" width="200" />
        <el-table-column prop="count" label="人数" width="200" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.container {
  margin: 20px 10px;
}
</style>
