import request from "../utils/request";

export function addComment(data) {
  return request.post("/comment/add", data);
}

export function deleteComment(id) {
  return request.delete(`/comment/${id}`);
}
