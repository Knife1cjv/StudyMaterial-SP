import request from "../utils/request";

export function uploadImage(file, category = "common") {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("category", category);
  return request.post("/file/upload/image", formData);
}

export function uploadDocument(file) {
  const formData = new FormData();
  formData.append("file", file);
  return request.post("/file/upload/document", formData);
}
