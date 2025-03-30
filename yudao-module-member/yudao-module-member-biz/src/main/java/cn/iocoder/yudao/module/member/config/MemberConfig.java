package cn.iocoder.yudao.module.member.config;

import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.member.config.properties.MemberProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.FileNotFoundException;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 03:49
 **/
@Slf4j
@Configuration
@EnableConfigurationProperties(MemberProperties.class)
public class MemberConfig implements WebMvcConfigurer {

    /**
     * 会员资源文件上传目录
     */
    private static String UPLOAD_DIRECTORY;

    private final MemberProperties properties;

    public MemberConfig(MemberProperties properties) throws FileNotFoundException {
        UPLOAD_DIRECTORY = properties.getUploadPath();
        if (StringUtils.isEmpty(UPLOAD_DIRECTORY)) {
            UPLOAD_DIRECTORY = SpringUtils.getAppParentDirectory() + "/_xy_member/";
        }
        UPLOAD_DIRECTORY = StringUtils.appendIfMissing(FileExUtils.normalizePath(UPLOAD_DIRECTORY), "/");
        FileExUtils.mkdirs(UPLOAD_DIRECTORY);
        properties.setUploadPath(UPLOAD_DIRECTORY);
        log.info("Member upload directory: " + UPLOAD_DIRECTORY);
        this.properties = properties;
    }

    /**
     * 获取会员相关资源文件上传根目录
     */
    public static String getUploadDir() {
        return UPLOAD_DIRECTORY;
    }

    /**
     * 获取资源文件预览地址前缀
     */
    public static String getResourcePrefix() {
        return "member_preview/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        /** 本地文件上传路径 */
        registry.addResourceHandler(getResourcePrefix() + "**")
                .addResourceLocations(getFileResourcePath());
    }


    private String getFileResourcePath() {
        String path = this.properties.getUploadPath();
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            return "file:///" + path.replace("\\", "/"); // Windows 需要 3 个斜杠
        } else {
            return "file://" + path; // Linux/macOS 需要 2 个斜杠
        }
    }
}
