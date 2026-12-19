import request from "../utils/request";

export function getFavoriteList(params) {
  return request.get("/favorite/list", { params });
}

export function addFavorite(materialId) {
  return request.post("/favorite/add", null, { params: { materialId } });
}

export function removeFavorite(materialId) {
  return request.delete(`/favorite/${materialId}`);
}
