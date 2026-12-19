import request from "../utils/request";

export function getSubjectList(params) {
  return request.get("/subject/list", { params });
}

export function addSubject(data) {
  return request.post("/subject/add", data);
}

export function updateSubject(id, data) {
  return request.put(`/subject/${id}`, data);
}

export function deleteSubject(id) {
  return request.delete(`/subject/${id}`);
}
