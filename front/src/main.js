import { createApp } from "vue";
import { createPinia } from "pinia";
import ElementPlus from "element-plus";
import router from "./router";
import "./style.css";
import "element-plus/dist/index.css";
import * as ElementPlusIconsVue from "@element-plus/icons-vue";
import { useConfigStore } from "./stores/config";
import { setMediaDefaults } from "./utils/media";
import App from "./App.vue";

const app = createApp(App);

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

const pinia = createPinia();
app.use(pinia);
app.use(router);
app.use(ElementPlus, { size: "default", zIndex: 3000 });

const configStore = useConfigStore(pinia);
configStore.loadPublicConfig().then((cfg) => setMediaDefaults(cfg));

//清除残留token
const staleToken = localStorage.getItem("token");
const staleUser = localStorage.getItem("user");
if (staleToken && (!staleUser || staleUser === "null")) {
  localStorage.removeItem("token");
}

app.mount("#app");
