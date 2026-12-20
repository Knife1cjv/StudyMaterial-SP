import axios from "axios";
import { ElMessage } from "element-plus";
import router from "../router";
import { useUserStore } from "../stores/user";
import { isPublicApi } from "./publicApi";

function clearSessionAndRedirectLogin(message) {
  const userStore = useUserStore();
  userStore.logout();
  const { path, fullPath } = router.currentRoute.value;
  if (path !== "/login") {
    router.push({ path: "/login", query: { redirect: fullPath } });
  }
  ElMessage.error(message);
}

const request = axios.create({
  baseURL: "/api",
  timeout: 30000,
});

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");
    const publicReq = isPublicApi(config.url, config.method);
    if (token && !publicReq) {
      config.headers["Authorization"] = "Bearer " + token;
    } else {
      delete config.headers["Authorization"];
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  },
);

request.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          if (router.currentRoute.value.meta?.guest) {
            useUserStore().logout();
            ElMessage.error("登录已过期，请重新登录后再操作");
          } else {
            clearSessionAndRedirectLogin("登录已过期，请重新登录");
          }
          break;
        case 403: {
          const publicReq = isPublicApi(
            error.config?.url,
            error.config?.method,
          );
          if (publicReq) {
            const userStore = useUserStore();
            userStore.logout();
            ElMessage.warning("请刷新页面后重试（已清除无效登录状态）");
          } else {
            clearSessionAndRedirectLogin("没有权限访问，请重新登录");
          }
          break;
        }
        case 500:
          ElMessage.error("服务器错误");
          break;
        default:
          ElMessage.error(error.response.data?.message || "请求失败");
      }
    } else {
      ElMessage.error("网络连接失败");
    }
    return Promise.reject(error);
  },
);

export default request;
