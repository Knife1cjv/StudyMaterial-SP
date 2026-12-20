import { reactive } from "vue";

const UPLOAD_IMAGE_PREFIX = "/uploads/images/";
const DEFAULT_COVER_PATH = "/uploads/images/covers/default.jpg";
const DEFAULT_AVATAR_PATH = "/uploads/images/avatars/default.jpg";

const runtimeDefaults = reactive({
  default_avatar: "",
  default_cover: "",
});

function configValue(value) {
  return typeof value === "string" ? value.trim() : "";
}

export function setMediaDefaults(config) {
  if (!config) return;
  runtimeDefaults.default_avatar = configValue(config.default_avatar);
  runtimeDefaults.default_cover = configValue(config.default_cover);
}

/**
 * 将后端 upload 图片目录下存储的路径转换为前端可访问地址。
 * 只接受 `/uploads/images/...`，不接受外链、本地资源或其它上传目录。
 */
export function backendMediaUrl(path) {
  if (!path || typeof path !== "string") return "";
  const p = path.trim();
  if (!p.startsWith(UPLOAD_IMAGE_PREFIX)) return "";

  const relativePath = p.slice(UPLOAD_IMAGE_PREFIX.length);
  if (
    !relativePath ||
    relativePath.includes("\\") ||
    relativePath.split("/").some((part) => !part || part === "." || part === "..")
  ) {
    return "";
  }
  return "/api" + p;
}

export function resolveDefaultCoverUrl() {
  return (
    backendMediaUrl(runtimeDefaults.default_cover) ||
    backendMediaUrl(DEFAULT_COVER_PATH)
  );
}

export function resolveDefaultAvatarUrl() {
  return (
    backendMediaUrl(runtimeDefaults.default_avatar) ||
    backendMediaUrl(DEFAULT_AVATAR_PATH)
  );
}

/** 资料封面只使用后端图片，空值或非法路径回退到后端默认封面。 */
export function resolveMaterialCoverUrl(coverImage) {
  return backendMediaUrl(coverImage) || resolveDefaultCoverUrl();
}

/** 用户头像只使用后端图片，空值或非法路径回退到后端默认头像。 */
export function resolveUserAvatarUrl(avatarPath) {
  return backendMediaUrl(avatarPath) || resolveDefaultAvatarUrl();
}

/** 普通上传文件仍走后端 uploads；图片不能使用这个分支。 */
function resolveUploadFileUrl(path) {
  if (!path || typeof path !== "string") return "";
  const p = path.trim();
  if (/^https?:\/\//i.test(p)) return p;
  if (p.startsWith("/api/uploads/")) return p;
  if (p.startsWith("/uploads/")) return "/api" + p;
  if (p.startsWith("uploads/")) return "/api/" + p;
  return "";
}

/**
 * @param {string} path
 * @param {"cover"|"avatar"|"image"|"file"} type
 */
export function resolveMediaUrl(path, type = "cover") {
  if (type === "file") return resolveUploadFileUrl(path);
  if (type === "avatar") return resolveUserAvatarUrl(path);
  if (type === "image") return backendMediaUrl(path);
  return resolveMaterialCoverUrl(path);
}
