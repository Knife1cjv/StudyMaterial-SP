import request from "../utils/request";

export function getPublicConfig() {
  return request.get("/config/public");
}
