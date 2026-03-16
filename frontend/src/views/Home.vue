<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon :size="24"><Document /></el-icon>
          <span>资费备案助手</span>
        </div>
        <div class="nav">
          <el-menu mode="horizontal" :default-active="activeMenu" router>
            <el-menu-item index="/">备案列表</el-menu-item>
            <el-menu-item index="/filing/create">新建备案</el-menu-item>
          </el-menu>
        </div>
        <div class="user-info">
          <el-dropdown>
            <span class="user-name">
              <el-icon><User /></el-icon>
              管理员
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人设置</el-dropdown-item>
                <el-dropdown-item divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-main class="main">
      <router-view />
    </el-main>

    <!-- 灵犀助手 - 悬浮聊天窗口 -->
    <LingxiAssistant />
  </div>
</template>

<script setup>
import { computed, useRoute } from 'vue'
import { Document, User } from '@element-plus/icons-vue'
import LingxiAssistant from '@/components/LingxiAssistant.vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.home-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-content {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
}

.nav {
  flex: 1;
  display: flex;
  justify-content: center;
}

.nav :deep(.el-menu) {
  background: transparent;
  border: none;
}

.nav :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.9);
}

.nav :deep(.el-menu-item:hover),
.nav :deep(.el-menu-item.is-active) {
  color: white;
  background: rgba(255, 255, 255, 0.2);
}

.user-info {
  color: white;
}

.user-name {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.main {
  flex: 1;
  padding: 20px;
  overflow: auto;
}
</style>
