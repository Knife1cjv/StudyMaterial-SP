import request from "../utils/request";

export function getPlatformOverview() {
  return request.get("/platform/overview");
}

export function getTargetYears() {
  return request.get("/platform/target-years");
}
