import request from "../utils/request";

export function getDashboard() {
  return request.get("/admin/dashboard");
}

export function getUsers(params) {
  return request.get("/admin/users", { params });
}

export function toggleUserStatus(id) {
  return request.put(`/admin/user/${id}/status`);
}

export function getAuditors(params) {
  return request.get("/admin/auditors", { params });
}

export function getAdminMaterials(params) {
  return request.get("/admin/materials", { params });
}

export function updateMaterialStatus(id, status) {
  return request.put(`/admin/material/${id}/status`, null, {
    params: { status },
  });
}

export function deleteMaterial(id) {
  return request.delete(`/admin/material/${id}`);
}

export function getAdminCategories() {
  return request.get("/admin/categories");
}

export function getAdminCategoryPage(params) {
  return request.get("/admin/categories/page", { params });
}

export function addAdminCategory(data) {
  return request.post("/admin/category", data);
}

export function updateAdminCategory(id, data) {
  return request.put(`/admin/category/${id}`, data);
}

export function deleteAdminCategory(id) {
  return request.delete(`/admin/category/${id}`);
}

export function getAdminReports(params) {
  return request.get("/admin/reports", { params });
}

export function handleReport(id, data) {
  return request.put(`/admin/report/${id}/handle`, data);
}

export function getAdminAnnouncements(params) {
  return request.get("/admin/announcements", { params });
}

export function addAnnouncement(data) {
  return request.post("/admin/announcement", data);
}

export function updateAnnouncement(id, data) {
  return request.put(`/admin/announcement/${id}`, data);
}

export function deleteAnnouncement(id) {
  return request.delete(`/admin/announcement/${id}`);
}

export function getConfig() {
  return request.get("/admin/config");
}

export function updateConfig(data) {
  return request.put("/admin/config", data);
}

export function getAdminLogs(params) {
  return request.get("/admin/logs", { params });
}

export function getMonthlyStats() {
  return request.get("/admin/stats/monthly");
}
