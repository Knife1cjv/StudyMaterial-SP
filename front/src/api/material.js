import request from "../utils/request";

export function getMaterialList(params) {
  return request.get("/material/list", { params });
}

export function getMaterialDetail(id) {
  return request.get(`/material/detail/${id}`);
}

export function downloadMaterial(id) {
  return request.post(`/material/download/${id}`);
}

export function toggleFavorite(id) {
  return request.post(`/material/favorite/${id}`);
}

export function toggleLike(id) {
  return request.post(`/material/like/${id}`);
}

export function getMaterialComments(id, params) {
  return request.get(`/material/comments/${id}`, { params });
}

export function getMyUploads(params) {
  return request.get("/material/my-uploads", { params });
}

export function addMaterial(data) {
  return request.post("/material/add", data);
}

export function updateMaterial(id, data) {
  return request.put(`/material/${id}`, data);
}

export function deleteMyMaterial(id) {
  return request.delete(`/material/${id}`);
}

export function getHotMaterials(params) {
  return request.get("/material/hot", { params });
}

export function getLatestMaterials(params) {
  return request.get("/material/latest", { params });
}
