import request from "../utils/request";

export function addFeedback(data) {
  return request.post("/feedback/add", data);
}
