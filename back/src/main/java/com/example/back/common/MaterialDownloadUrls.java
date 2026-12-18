package com.example.back.common;

/**
 * 资料下载链接：种子资料走系统默认外链，用户上传为 http(s) 网盘/直链。
 */
public final class MaterialDownloadUrls {

    public static final String DEFAULT_FALLBACK = "https://nodejs.org/zh-cn/download";

    private MaterialDownloadUrls() {
    }

    public static boolean isExternalUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        String t = url.trim();
        return t.startsWith("http://") || t.startsWith("https://");
    }

    public static boolean isValidUserDownloadLink(String url) {
        return url != null && !url.trim().isEmpty();
    }

    /** 有用户填写内容则原样返回；为空时使用系统默认（种子资料等） */
    public static String resolve(String fileUrl, String configuredDefault) {
        if (fileUrl != null && !fileUrl.trim().isEmpty()) {
            return fileUrl.trim();
        }
        if (configuredDefault != null && !configuredDefault.trim().isEmpty()) {
            return configuredDefault.trim();
        }
        return DEFAULT_FALLBACK;
    }
}
