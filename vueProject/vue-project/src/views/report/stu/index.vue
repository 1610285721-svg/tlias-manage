<script setup>
import { ref, onMounted } from 'vue'
import { getStudentDegreeDataApi, getStudentCountDataApi } from '@/api/report'

const degreeData = ref([])
const countData = ref({ clazzList: [], dataList: [] })

onMounted(() => {
  loadDegreeData()
  loadCountData()
})

const loadDegreeData = async () => {
  const result = await getStudentDegreeDataApi()
  if (result.code === 1) {
    degreeData.value = result.data
  }
}

const loadCountData = async () => {
  const result = await getStudentCountDataApi()
  if (result.code === 1) {
    // 注意：后端复用 JobOption，字段是 jobList 和 dataList
    countData.value = result.data
  }
}
</script>

<template>
  <h1>学员信息统计</h1>

  <!-- 学员学历统计 -->
  <div class="container">
    <el-card>
      <template #header>
        <span style="font-weight: bold; font-size: 16px;">学员学历统计</span>
      </template>
      <el-table :data="degreeData" border stripe style="width: 400px">
        <el-table-column prop="name" label="学历" width="200" />
        <el-table-column prop="value" label="人数" width="200" />
      </el-table>
    </el-card>
  </div>

  <!-- 班级人数统计 -->
  <div class="container">
    <el-card>
      <template #header>
        <span style="font-weight: bold; font-size: 16px;">班级人数统计</span>
      </template>
      <el-table :data="countData.jobList ? countData.jobList.map((name, idx) => ({ name, count: countData.dataList[idx] })) : []" border stripe style="width: 400px">
        <el-table-column prop="name" label="班级" width="200" />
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
