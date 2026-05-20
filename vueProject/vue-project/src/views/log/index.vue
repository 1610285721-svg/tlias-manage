<script setup>
import { ref, onMounted } from 'vue'
import { queryPageApi } from '@/api/log'

const logList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(() => {
  search()
})

const search = async () => {
  const result = await queryPageApi(currentPage.value, pageSize.value)
  if (result.code === 1) {
    logList.value = result.data.rows
    total.value = result.data.total
  }
}

const handleSizeChange = () => search()
const handleCurrentChange = () => search()
</script>

<template>
  <h1>操作日志</h1>

  <div class="container">
    <el-table :data="logList" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="60" />
      <el-table-column prop="operateEmpName" label="操作人" width="100" />
      <el-table-column prop="operateEmpId" label="操作人ID" width="100" />
      <el-table-column prop="className" label="类名" min-width="280" show-overflow-tooltip />
      <el-table-column prop="methodName" label="方法名" width="120" />
      <el-table-column prop="methodParams" label="方法参数" min-width="200" show-overflow-tooltip />
      <el-table-column prop="returnValue" label="返回值" min-width="180" show-overflow-tooltip />
      <el-table-column prop="costTime" label="耗时(ms)" width="90" />
      <el-table-column prop="operateTime" label="操作时间" width="180" />
    </el-table>
  </div>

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
</template>

<style scoped>
.container {
  margin: 20px 10px;
}
</style>
