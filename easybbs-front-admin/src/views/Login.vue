<template>
  <div class="login-body">
    <div class="login-panel">
      <el-form
        :model="formData"
        :rules="rules"
        ref="formDataRef"
        label-width="80px"
      >
      <!--账号-->
        <el-form-item label="" prop="account" >
          <el-input clearable placeholder="请输入账号" v-model="formData.account" size="large">
            <template #prefix>
              <span class="iconfont icon-account">
              </span>
            </template>
          </el-input>
        </el-form-item>
        <!--密码-->
        <el-form-item label="" prop="password" >
          <el-input clearable placeholder="请输入密码" v-model="formData.password" size="large">
            <template #prefix>
              <span class="iconfont icon-password">
              </span>
            </template>
          </el-input>
        </el-form-item>
        <!--验证码-->
        <el-form-item label="" prop="checkCode" >
          <div class="check-code-panel">

          <el-input clearable placeholder="请输入验证码" v-model="formData.code" size="large">
            <template #prefix>
              <span class="iconfont icon-code">
              </span>
            </template>
          </el-input>
          <img :src="checkCodeUrl" class="check-code" @click="changeCheckCode">
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :style="{'width':'100%'}" @click="login">登录</el-button>
        </el-form-item>
      </el-form>
      </div>
  </div>
</template>

<script setup>
// 导入依赖
import {ref,reactive, getCurrentInstance} from "vue";
import {useRouter, useRoute} from "vue-router";
const {proxy} = getCurrentInstance();
const router = useRouter();
const route = useRoute();

const api = {
  checkCode:"api/checkCode",
  login:"/login",
}

const formData = ref({});
const formDataRef = ref();
const rules = {
  title:[{required:true, message:"请输入内容"}],
}
// 验证码图片地址
const checkCodeUrl = ref(api.checkCode);
// 登录接口
const changeCheckCode = () => {
  checkCodeUrl.value = api.checkCode + "?" + new Date().getTime();
}

const login = () => {
  formDataRef.value.validate((valid) => {
    if (valid) {
      proxy.$http.post(api.login, formData.value).then((res) => {
        if (res.code === 200) {
          proxy.$message.success("登录成功");
          router.push({name:"首页"});
        } else {
          proxy.$message.error(res.msg);
        }
      })
    } else {
      proxy.$message.error("请填写完整信息");
    }
  })
}
</script>

<style lang="scss">
.login-body {
  width: 100%;
  height:calc(100vh);
  background-size: cover;
  background-position: center;
  background-image:url(../assets/login-bg.jpg);
  .login-panel {
    margin-top: 150px;
    width: 350px;
    float: right;
    margin-right: 100px;
    padding: 20px;
    background-color: rgba(255, 255, 255, 0.6);
    border-radius: 5px;
    box-shadow: 2px 2px 10px #ddd;
    .login-title {
      font-size: 25px;
      font-weight: bold;
      text-align: center;
      margin-bottom: 20px;
    }
    .check-code-panel {
      width: 100%;
      display: flex;
      align-items: center;
      .input-panel {
        flex: 1;
        margin-right: 5px;
      }
      .check-code {
        cursor: pointer;
      }
    }
  }
}
</style>
