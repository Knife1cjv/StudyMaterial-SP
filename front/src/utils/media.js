let runtimeDefaults = {
  default_avatar: "",
  default_cover: "",
};

const bundledCovers = import.meta.glob("../assets/images/covers/cover_*.jpg", {
  eager: true,
  import: "default",
});

const bundledAvatars = import.meta.glob(
  "../assets/images/avatars/avatar_*.jpg",
  {
    eager: true,
    import: "default",
  },
);

export function setMediaDefaults(config) {
  if (!config) return;
  runtimeDefaults = {
    default_avatar: config.default_avatar || "",
    default_cover: config.default_cover || "",
  };
}

function normalizeStoredPath(path) {
  if (!path || typeof path !== "string") return path;
  let p = path.trim();
  if (p.endsWith(".png")) {
    p = p.replace(/\.png$/i, ".jpg");
  }
  return p;
}

function toApiUploadUrl(path) {
  if (!path) return "";
  if (path.startsWith("http://") || path.startsWith("https://")) return path;
  if (path.startsWith("/uploads/") || path.startsWith("/")) {
    return "/api" + path;
  }
  return "/api/uploads/" + path.replace(/^\/+/, "");
}

function findBundledByFileName(modules, fileName) {
  if (!fileName) return "";
  const entry = Object.entries(modules).find(([key]) =>
    key.replace(/\\/g, "/").includes("/" + fileName),
  );
  return entry ? entry[1] : "";
}

/** 与 init.sql 中 cover_01~cover_24 对应的本地打包封面（API 不可用时兜底） */
export function resolveLocalCoverUrl(coverImage, materialId) {
  const path = normalizeStoredPath(coverImage);
  let fileName = "";
  const fromPath = path && path.match(/cover_(\d+)\.jpg/i);
  if (fromPath) {
    fileName = `cover_${fromPath[1].padStart(2, "0")}.jpg`;
  } else if (materialId != null) {
    const id = Number(materialId);
    if (id >= 1 && id <= 24) {
      fileName = `cover_${String(id).padStart(2, "0")}.jpg`;
    }
  }
  const hit = findBundledByFileName(bundledCovers, fileName);
  if (hit) return hit;
  const fallbackPath = normalizeStoredPath(runtimeDefaults.default_cover);
  const fallbackName =
    fallbackPath && fallbackPath.match(/([^/]+\.jpg)$/i)?.[1];
  return (
    findBundledByFileName(bundledCovers, fallbackName) ||
    findBundledByFileName(bundledCovers, "cover_01.jpg")
  );
}

const bundledDefaultAvatar =
  findBundledByFileName(bundledAvatars, "avatar_01.jpg") ||
  Object.values(bundledAvatars)[0] ||
  "";

export function resolveLocalAvatarUrl(avatarPath) {
  return resolveUserAvatarUrl(avatarPath, null);
}

/** 头像展示一律走 assets，与 init.sql 中 avatar_01~10 或默认图对应 */
export function resolveUserAvatarUrl(avatarPath, userId) {
  const path = normalizeStoredPath(avatarPath);
  if (path) {
    const fromPath = path.match(/avatar_(\d+)\.jpg/i);
    if (fromPath) {
      const hit = findBundledByFileName(
        bundledAvatars,
        `avatar_${fromPath[1].padStart(2, "0")}.jpg`,
      );
      if (hit) return hit;
    }
  }
  if (userId != null) {
    const id = Number(userId);
    if (id >= 1 && id <= 10) {
      const hit = findBundledByFileName(
        bundledAvatars,
        `avatar_${String(id).padStart(2, "0")}.jpg`,
      );
      if (hit) return hit;
    }
  }
  return bundledDefaultAvatar;
}

export function isSeedCoverPath(coverImage) {
  const path = normalizeStoredPath(coverImage);
  return !!(path && /\/covers\/cover_\d+\.jpg$/i.test(path));
}

/** 资料列表/详情封面：种子数据走打包图，用户上传走 /api/uploads */
export function resolveMaterialCoverUrl(coverImage, materialId) {
  if (isSeedCoverPath(coverImage)) {
    return resolveLocalCoverUrl(coverImage, materialId);
  }
  return resolveMediaUrl(coverImage, "cover");
}

export function resolveMediaUrl(path, type = "cover") {
  path = normalizeStoredPath(path);
  if (type === "file") {
    if (!path) return "";
    return toApiUploadUrl(path);
  }
  if (type === "avatar") {
    return resolveUserAvatarUrl(path);
  }
  const fallback = runtimeDefaults.default_cover;
  if (!path || path.startsWith("http://") || path.startsWith("https://")) {
    path = normalizeStoredPath(fallback);
  }
  if (!path) {
    return resolveLocalCoverUrl("", null);
  }
  return toApiUploadUrl(path);
}
