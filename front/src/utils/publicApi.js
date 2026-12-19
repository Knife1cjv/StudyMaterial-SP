/** 游客可访问的接口：请求时不带 JWT，避免过期/错误 token 导致 403 */
const PUBLIC_PREFIXES = [
  "/auth/login",
  "/auth/register",
  "/config/public",
  "/material/list",
  "/material/detail/",
  "/material/hot",
  "/material/latest",
  "/material/comments/",
  "/material/download/",
  "/category/",
  "/subject/",
  "/platform/",
  "/announcement/",
];

export function isPublicApi(url, method = "get") {
  if (!url) return false;
  const path = url.split("?")[0];
  const m = (method || "get").toLowerCase();
  if (m === "post" && path.includes("/material/download/")) return true;
  if (m !== "get") return false;
  return PUBLIC_PREFIXES.some((prefix) => path.startsWith(prefix));
}
