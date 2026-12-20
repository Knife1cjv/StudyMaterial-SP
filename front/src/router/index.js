import { createRouter, createWebHistory } from "vue-router";
import { useUserStore } from "../stores/user";
import { useConfigStore } from "../stores/config";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/common/Login.vue"),
    meta: { title: "登录", noAuth: true },
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("../views/common/Register.vue"),
    meta: { title: "注册", noAuth: true },
  },
  {
    path: "/",
    component: () => import("../views/common/Layout.vue"),
    children: [
      {
        path: "",
        redirect: "/materials",
        meta: { guest: true },
      },
      {
        path: "home",
        name: "Home",
        component: () => import("../views/student/Home.vue"),
        meta: { title: "平台概览", guest: true },
      },
      {
        path: "materials",
        name: "Materials",
        component: () => import("../views/student/Materials.vue"),
        meta: { title: "资料下载", guest: true },
      },
      {
        path: "material/:id",
        name: "MaterialDetail",
        component: () => import("../views/student/MaterialDetail.vue"),
        meta: { title: "资料详情", guest: true },
      },
      {
        path: "upload/:id?",
        name: "Upload",
        component: () => import("../views/student/Upload.vue"),
        meta: { title: "上传资料", guest: true },
      },
      {
        path: "favorites",
        name: "Favorites",
        component: () => import("../views/student/Favorites.vue"),
        meta: { title: "我的收藏", guest: true },
      },
      {
        path: "my-uploads",
        name: "MyUploads",
        component: () => import("../views/student/MyUploads.vue"),
        meta: { title: "我的上传", guest: true },
      },
      {
        path: "profile",
        name: "Profile",
        component: () => import("../views/student/Profile.vue"),
        meta: { title: "个人中心", guest: true },
      },
      {
        path: "notifications",
        name: "Notifications",
        component: () => import("../views/student/Notifications.vue"),
        meta: { title: "消息通知", guest: true },
      },
      {
        path: "announcements",
        name: "Announcements",
        component: () => import("../views/student/Announcements.vue"),
        meta: { title: "公告列表", guest: true },
      },
      {
        path: "announcement/:id",
        name: "AnnouncementDetail",
        component: () => import("../views/student/AnnouncementDetail.vue"),
        meta: { title: "公告详情", guest: true },
      },
    ],
  },
  {
    path: "/auditor",
    component: () => import("../views/auditor/AuditorLayout.vue"),
    meta: { roles: [1, 2] },
    redirect: "/auditor/dashboard",
    children: [
      {
        path: "dashboard",
        name: "AuditorDashboard",
        component: () => import("../views/auditor/Dashboard.vue"),
        meta: { title: "审核工作台", roles: [1, 2] },
      },
      {
        path: "materials",
        name: "AuditorMaterials",
        component: () => import("../views/auditor/MaterialAudit.vue"),
        meta: { title: "资料审核", roles: [1, 2] },
      },
      {
        path: "categories",
        name: "AuditorCategories",
        component: () => import("../views/auditor/CategoryManage.vue"),
        meta: { title: "分类管理", roles: [1, 2] },
      },
      {
        path: "reports",
        name: "AuditorReports",
        component: () => import("../views/auditor/ReportManage.vue"),
        meta: { title: "举报处理", roles: [1, 2] },
      },
      {
        path: "statistics",
        name: "AuditorStatistics",
        component: () => import("../views/auditor/Statistics.vue"),
        meta: { title: "数据统计", roles: [1, 2] },
      },
      {
        path: "notifications",
        name: "AuditorNotifications",
        component: () => import("../views/auditor/MessageManage.vue"),
        meta: { title: "消息管理", roles: [1, 2] },
      },
      {
        path: "feedbacks",
        name: "AuditorFeedbacks",
        component: () => import("../views/auditor/FeedbackManage.vue"),
        meta: { title: "用户反馈", roles: [1, 2] },
      },
      {
        path: "work-logs",
        name: "AuditorWorkLogs",
        component: () => import("../views/auditor/WorkLog.vue"),
        meta: { title: "工作日志", roles: [1, 2] },
      },
      {
        path: "export",
        name: "AuditorExport",
        component: () => import("../views/auditor/DataExport.vue"),
        meta: { title: "数据导出", roles: [1, 2] },
      },
    ],
  },
  {
    path: "/admin",
    component: () => import("../views/admin/AdminLayout.vue"),
    meta: { roles: [2] },
    redirect: "/admin/dashboard",
    children: [
      {
        path: "dashboard",
        name: "AdminDashboard",
        component: () => import("../views/admin/Dashboard.vue"),
        meta: { title: "数据概览", roles: [2] },
      },
      {
        path: "users",
        name: "AdminUsers",
        component: () => import("../views/admin/UserManage.vue"),
        meta: { title: "用户管理", roles: [2] },
      },
      {
        path: "auditors",
        name: "AdminAuditors",
        component: () => import("../views/admin/AuditorManage.vue"),
        meta: { title: "审核员管理", roles: [2] },
      },
      {
        path: "materials",
        name: "AdminMaterials",
        component: () => import("../views/admin/MaterialManage.vue"),
        meta: { title: "资料管理", roles: [2] },
      },
      {
        path: "categories",
        name: "AdminCategories",
        component: () => import("../views/admin/CategoryManage.vue"),
        meta: { title: "分类管理", roles: [2] },
      },
      {
        path: "reports",
        name: "AdminReports",
        component: () => import("../views/admin/ReportManage.vue"),
        meta: { title: "举报管理", roles: [2] },
      },
      {
        path: "announcements",
        name: "AdminAnnouncements",
        component: () => import("../views/admin/AnnouncementManage.vue"),
        meta: { title: "公告管理", roles: [2] },
      },
      {
        path: "settings",
        name: "AdminSettings",
        component: () => import("../views/admin/SystemSettings.vue"),
        meta: { title: "系统设置", roles: [2] },
      },
      {
        path: "logs",
        name: "AdminLogs",
        component: () => import("../views/admin/OperationLog.vue"),
        meta: { title: "操作日志", roles: [2] },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

function isPublicRoute(to) {
  return to.matched.some((record) => record.meta.noAuth || record.meta.guest);
}

router.beforeEach(async (to, from, next) => {
  const configStore = useConfigStore();
  if (!configStore.loaded) {
    await configStore.loadPublicConfig();
  }
  const siteName = configStore.publicConfig.site_name || "";
  document.title =
    to.meta.title && siteName
      ? `${to.meta.title} - ${siteName}`
      : to.meta.title || siteName || "";

  if (to.path === "/" || to.path === "") {
    next("/materials");
    return;
  }

  // 直接打开 /login 且非从站内跳转时，进入资料下载页（登录请点右上角「登录」）
  if (to.path === "/login" && !to.query.redirect && !from.name) {
    next("/materials");
    return;
  }

  if (isPublicRoute(to)) {
    next();
    return;
  }
  const userStore = useUserStore();
  if (!userStore.token) {
    next({ path: "/login", query: { redirect: to.fullPath } });
    return;
  }
  const requiredRoles = to.matched
    .map((record) => record.meta.roles)
    .filter((roles) => roles && roles.length > 0);
  if (userStore.token && requiredRoles.length > 0) {
    const role = userStore.user?.role;
    const allowed = requiredRoles.every((roles) => roles.includes(role));
    if (!allowed) {
      next("/materials");
      return;
    }
  }
  next();
});

export default router;
