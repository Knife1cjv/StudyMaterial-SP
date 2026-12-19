import request from "../utils/request";

export function getAuditorDashboard() {
  return request.get("/auditor/dashboard");
}

export function getAuditorMaterials(params) {
  return request.get("/auditor/materials", { params });
}

export function getMaterialDetail(id) {
  return request.get(`/auditor/material/${id}`);
}

export function auditMaterial(id, data) {
  return request.put(`/auditor/material/${id}/audit`, data);
}

export function getAuditorCategories() {
  return request.get("/auditor/categories");
}

export function getAuditorCategoryPage(params) {
  return request.get("/auditor/categories/page", { params });
}

export function addAuditorCategory(data) {
  return request.post("/auditor/category", data);
}

export function updateAuditorCategory(id, data) {
  return request.put(`/auditor/category/${id}`, data);
}

export function deleteAuditorCategory(id) {
  return request.delete(`/auditor/category/${id}`);
}

export function getAuditorReports(params) {
  return request.get("/auditor/reports", { params });
}

export function handleAuditorReport(id, data) {
  return request.put(`/auditor/report/${id}/handle`, data);
}

export function getAuditorStatistics() {
  return request.get("/auditor/statistics");
}

export function getAuditorNotifications(params) {
  return request.get("/auditor/notifications", { params });
}

export function getAuditorFeedbacks(params) {
  return request.get("/auditor/feedbacks", { params });
}

export function handleFeedback(id, data) {
  return request.put(`/auditor/feedback/${id}/handle`, data);
}

export function getWorkLogs(params) {
  return request.get("/auditor/work-logs", { params });
}

export function addWorkLog(data) {
  return request.post("/auditor/work-log", data);
}

export function exportMaterials() {
  return request.get("/auditor/export/materials");
}
