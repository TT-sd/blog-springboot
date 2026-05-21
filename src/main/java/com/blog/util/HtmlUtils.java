package com.blog.util;

/**
 * HTML 工具类，提供 HTML 内容处理方法。
 */
public class HtmlUtils {

    /**
     * 从 HTML 内容中提取纯文本，去除所有 HTML 标签。
     * @param html HTML 内容
     * @return 纯文本内容
     */
    public static String stripHtml(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        // 移除 HTML 标签
        String text = html.replaceAll("<[^>]*>", "");
        // 解码常见的 HTML 实体
        text = text.replace("&nbsp;", " ")
                   .replace("&lt;", "<")
                   .replace("&gt;", ">")
                   .replace("&amp;", "&")
                   .replace("&quot;", "\"")
                   .replace("&#39;", "'");
        // 移除多余的空白字符
        text = text.replaceAll("\\s+", " ").trim();
        return text;
    }

    /**
     * 从 HTML 内容中提取摘要（前 N 个字符）。
     * @param html HTML 内容
     * @param maxLength 最大长度
     * @return 摘要文本
     */
    public static String getExcerpt(String html, int maxLength) {
        String text = stripHtml(html);
        if (text.length() > maxLength) {
            return text.substring(0, maxLength) + "...";
        }
        return text;
    }
}
