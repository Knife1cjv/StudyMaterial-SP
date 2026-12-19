import { resolveMediaUrl } from "./media";

/** 展示用：外链与普通文字原样返回，本地上传路径转为可访问地址 */
export function formatMaterialDownloadDisplay(fileUrl) {
  if (!fileUrl) return "";
  const url = fileUrl.trim();
  if (/^https?:\/\//i.test(url)) return url;
  if (url.startsWith("/uploads") || url.startsWith("uploads/")) {
    return resolveMediaUrl(url, "file");
  }
  return url;
}
