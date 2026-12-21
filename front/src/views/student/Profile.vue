<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import GuestLoginPrompt from '../../components/GuestLoginPrompt.vue'

import { ElMessage } from 'element-plus'
import ImageUpload from '../../components/ImageUpload.vue'
import { addFeedback } from '../../api/feedback'

const userStore = useUserStore()
const user = computed(() => userStore.user)
const formRef = ref(null)
const form = reactive({
  realName: '', email: '', phone: '', avatar: '', gender: 0, school: '', major: '',
  targetYear: null, targetSchool: '', targetMajor: '', bio: ''
})
const pwdForm = reactive({ oldPassword: '', newPassword: '' })
const feedbackForm = reactive({ title: '', type: 2, content: '' })

onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.fetchUserInfo()
  }
  Object.assign(form, userStore.user || {})
})

async function handleSave() {
  const res = await userStore.doUpdateProfile(form)
  if (res.code === 200) {
    ElMessage.success('保存成功')
  } else {
    ElMessage.error(res.message)
  }
}

async function handlePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) { ElMessage.warning('请填写完整'); return }
  const res = await userStore.doUpdatePassword(pwdForm)
  if (res.code === 200) {
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } else {
    ElMessage.error(res.message)
  }
}

async function handleFeedback() {
  if (!feedbackForm.title?.trim() || !feedbackForm.content?.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  const res = await addFeedback({ ...feedbackForm })
  if (res.code === 200) {
    ElMessage.success('反馈已提交，感谢你的建议')
    feedbackForm.title = ''
    feedbackForm.content = ''
    feedbackForm.type = 2
  } else {
    ElMessage.error(res.message || '提交失败')
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">个人中心</div>
    </div>
    <GuestLoginPrompt v-if="!userStore.isLoggedIn" description="登录后查看与编辑个人资料" />
    <div v-else style="display: flex; gap: 24px">
      <!-- 用户信息卡 -->
      <div class="content-card" style="width: 320px; text-align: center">
        <div style="margin-bottom: 16px">
          <ImageUpload v-model="form.avatar" category="avatars" button-text="上传头像" avatar />
        </div>
        <h2 style="font-size: 20px; color: var(--color-text); margin-bottom: 4px">{{ user?.realName }}</h2>
        <p style="color: #909399; margin-bottom: 16px">@{{ user?.username }}</p>
        <div style="display: flex; justify-content: center; gap: 24px; margin-bottom: 16px">
          <div>
            <div style="font-size: 20px; font-weight: 600" class="text-soft-primary">{{ user?.points || 0 }}</div>
            <div style="font-size: 12px; color: var(--color-text-secondary)">积分</div>
          </div>
          <div>
            <div style="font-size: 20px; font-weight: 600" class="text-soft-green">{{ user?.uploadCount || 0 }}</div>
            <div style="font-size: 12px; color: var(--color-text-secondary)">上传</div>
          </div>
          <div>
            <div style="font-size: 20px; font-weight: 600" class="text-soft-warm">{{ user?.downloadCount || 0 }}</div>
            <div style="font-size: 12px; color: var(--color-text-secondary)">下载</div>
          </div>
        </div>
        <p style="color: #606266; font-size: 14px">{{ user?.bio || '暂无简介' }}</p>
      </div>
      <!-- 编辑表单 -->
      <div class="content-card" style="flex: 1">
        <div class="card-header"><span class="card-title">编辑资料</span></div>
        <el-form ref="formRef" :model="form" label-width="100px" size="large">
          <el-form-item label="昵称"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="form.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
              <el-radio :label="0">保密</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="院校"><el-input v-model="form.school" /></el-form-item>
          <el-form-item label="专业"><el-input v-model="form.major" /></el-form-item>
          <el-form-item label="目标年份"><el-input v-model.number="form.targetYear" placeholder="如 2026" /></el-form-item>
          <el-form-item label="目标院校"><el-input v-model="form.targetSchool" /></el-form-item>
          <el-form-item label="目标专业"><el-input v-model="form.targetMajor" /></el-form-item>
          <el-form-item label="个人简介"><el-input v-model="form.bio" type="textarea" :rows="3" /></el-form-item>
          <el-form-item><el-button type="primary" @click="handleSave">保存修改</el-button></el-form-item>
        </el-form>
        <el-divider />
        <div class="card-header"><span class="card-title">修改密码</span></div>
        <el-form :model="pwdForm" label-width="100px" size="large">
          <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password"
              show-password /></el-form-item>
          <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password"
              show-password /></el-form-item>
          <el-form-item><el-button type="warning" @click="handlePassword">修改密码</el-button></el-form-item>
        </el-form>
        <el-divider />
        <div class="card-header"><span class="card-title">意见反馈</span></div>
        <el-form :model="feedbackForm" label-width="100px" size="large">
          <el-form-item label="标题"><el-input v-model="feedbackForm.title" placeholder="简要描述问题" /></el-form-item>
          <el-form-item label="类型">
            <el-select v-model="feedbackForm.type" placeholder="请选择">
              <el-option label="功能建议" :value="1" />
              <el-option label="问题反馈" :value="2" />
              <el-option label="其他" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="内容"><el-input v-model="feedbackForm.content" type="textarea" :rows="4" /></el-form-item>
          <el-form-item><el-button type="primary" @click="handleFeedback">提交反馈</el-button></el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>