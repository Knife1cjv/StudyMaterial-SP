/** 前端装饰图（打包进 Vite，不依赖后端 uploads） */
// 素材文件缺失时不让整个路由加载失败：存在则自动打包，不存在则为空串
const bundledScenes = import.meta.glob(
  "../assets/images/scene/*.{jpg,jpeg,png,webp}",
  { eager: true, import: "default" },
);
const bundledDecors = import.meta.glob(
  "../assets/images/decor/*.{jpg,jpeg,png,webp}",
  { eager: true, import: "default" },
);

function pickByName(modules, fileName) {
  const entry = Object.entries(modules).find(([key]) =>
    key.replace(/\\/g, "/").endsWith("/" + fileName),
  );
  return entry ? entry[1] : "";
}

export const staticImages = {
  heroScene: pickByName(bundledScenes, "scene_01.jpg"),
  loginBackdrop: pickByName(bundledScenes, "scene_04.jpg"),
  guestEmpty: pickByName(bundledDecors, "decor_02.jpg"),
};
