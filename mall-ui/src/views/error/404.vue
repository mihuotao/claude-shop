<template>
  <div class="flex-center" style="min-height:60vh;flex-direction:column;gap:20px">
    <h1 style="font-size:72px;color:var(--primary)">404</h1>
    <p style="font-size:18px;color:var(--text-secondary)">页面不存在</p>
    <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
  </div>
</template>
