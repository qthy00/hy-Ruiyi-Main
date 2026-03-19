package cn.iocoder.yudao.framework.common.util.file;

import org.apache.tika.Tika;
import org.apache.tika.io.TikaInputStream;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.File;
import java.util.Set;


/**
 * @author Lilia
 * @Description 文件类型检测
 * @date 2025/11/13 13:17
 **/
public class FileValidationUtils {

    // 使用 ThreadLocal 避免 Tika 实例在多线程环境下的竞争问题
    private static final ThreadLocal<Tika> tikaThreadLocal = ThreadLocal.withInitial(Tika::new);

    /**
     * 校验文件类型是否在允许的 MIME 类型列表中
     * @param file Spring MVC 接收的上传文件
     * @param allowedMimeTypes 允许的 MIME 类型集合
     * @return 如果类型匹配，返回 true；否则抛出异常
     * @throws IOException 文件读取异常
     * @throws IllegalArgumentException 文件类型不匹配异常
     */
    public static boolean validateFile(MultipartFile file, Set<String> allowedMimeTypes) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        Tika tika = tikaThreadLocal.get();
        String detectedMimeType;

        // 使用 try-with-resources 确保流被正确关闭
        try (InputStream inputStream = file.getInputStream()) {
            // TikaInputStream 会自动处理 mark/reset，性能更好
            try (TikaInputStream tikaInputStream = TikaInputStream.get(inputStream)) {
                detectedMimeType = tika.detect(tikaInputStream);
            }
        }

        // 检查检测到的 MIME 类型是否在允许列表中
        if (!allowedMimeTypes.contains(detectedMimeType)) {
            throw new IllegalArgumentException(
                    String.format("不支持的文件类型。检测到的文件类型为: %s，允许的类型为: %s",
                            detectedMimeType, allowedMimeTypes)
            );
        }

        return true;
    }

    /**
     * 校验本地文件
     */
    public static boolean validateFile(File file, Set<String> allowedMimeTypes) throws IOException {
        Tika tika = tikaThreadLocal.get();
        String detectedMimeType = tika.detect(file);

        if (!allowedMimeTypes.contains(detectedMimeType)) {
            throw new IllegalArgumentException(
                    String.format("不支持的文件类型。检测到的文件类型为: %s", detectedMimeType)
            );
        }
        return true;
    }

    /**
     * 校验 MultipartFile 是否为指定的图片类型之一
     * @param file 上传的文件
     * @return 如果是图片，返回 true；否则返回 false
     * @throws IOException 如果文件读取失败
     */
    public static boolean isImage(MultipartFile file, Set<String> allowedMimeTypes) throws IOException {
        if (file.isEmpty()) {
            return false; // 空文件不是图片
        }

        // 获取 Tika 实例
        Tika tika = tikaThreadLocal.get();
        String detectedMimeType;

        // 使用 try-with-resources 确保流被正确关闭
        try (InputStream inputStream = file.getInputStream()) {
            // TikaInputStream 提供了更好的性能和标记/重置支持
            try (TikaInputStream tikaInputStream = TikaInputStream.get(inputStream)) {
                detectedMimeType = tika.detect(tikaInputStream);
            }
        }

        // 核心逻辑：检查检测到的 MIME 类型是否在白名单中
        return allowedMimeTypes.contains(detectedMimeType);
    }
}
