package cn.jinynet.starter.file.utils;

import cn.hutool.core.io.FileTypeUtil;

import java.io.InputStream;
import java.util.List;

/**
 * 文件类型检测工具
 * <p>
 * 根据文件扩展名判断文件所属类别。
 *
 * @author jinty
 * @since 1.0
 */

public final class FileTypeUtils extends FileTypeUtil {

    private FileTypeUtils() {
    }

    /** 图片扩展名 */
    private static final List<String> IMAGE_EXT = List.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico", "tiff"
    );

    /** 视频扩展名 */
    private static final List<String> VIDEO_EXT = List.of(
            "mp4", "avi", "mov", "wmv", "flv", "webm", "mkv", "m4v", "3gp"
    );

    /** 音频扩展名 */
    private static final List<String> AUDIO_EXT = List.of(
            "mp3", "wav", "ogg", "flac", "aac", "wma", "m4a"
    );

    /** 文档扩展名 */
    private static final List<String> DOCUMENT_EXT = List.of(
            "txt", "doc", "docx", "pdf", "xls", "xlsx", "ppt", "pptx", "csv", "md"
    );

    /** 压缩包扩展名 */
    private static final List<String> ARCHIVE_EXT = List.of(
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz"
    );

    /**
     * 根据扩展名检测文件类型
     *
     * @param extension 文件扩展名（可带或不带 "." 前缀）
     * @return 文件类型：image / video / audio / document / archive / other
     */
    public static String detect(String extension) {
        if (extension == null || extension.isEmpty()) {
            return "unknown";
        }
        String ext = extension.toLowerCase().replace(".", "");

        if (IMAGE_EXT.contains(ext)) return "image";
        if (VIDEO_EXT.contains(ext)) return "video";
        if (AUDIO_EXT.contains(ext)) return "audio";
        if (DOCUMENT_EXT.contains(ext)) return "document";
        if (ARCHIVE_EXT.contains(ext)) return "archive";

        return "other";
    }

    /**
     * 匹配媒体类型
     *
     * @param in          输入流
     * @param mediaTypes  媒体类型列表
     * @return 是否匹配
     */
    public static boolean matchMedia(InputStream in, String... mediaTypes) {
        String type = getType(in);
        if (type ==  null) {
            return false;
        }
        for (String mediaType : mediaTypes) {
            if (type.equalsIgnoreCase(mediaType)) {
                return true;
            }
        }
        return false;
    }
}
