package cn.iocoder.yudao.module.infra.framework.file.core.client.local;

import cn.hutool.core.io.FileUtil;
import cn.iocoder.yudao.module.infra.framework.file.core.client.AbstractFileClient;
import org.dromara.hutool.core.date.DateUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 本地文件客户端
 *
 * @author 芋道源码
 */
public class LocalFileClient extends AbstractFileClient<LocalFileClientConfig> {

    public LocalFileClient(Long id, LocalFileClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
        // 补全风格。例如说 Linux 是 /，Windows 是 \
        if (!config.getBasePath().endsWith(File.separator)) {
            config.setBasePath(config.getBasePath() + File.separator);
        }
    }

    @Override
    public String upload(byte[] content, String path, String type, String category) {
        // 创建目录
        String targetPath = getFilePath(path, type, category);
        // 执行写入
        String filePath = config.getBasePath() + "/" + targetPath;

        FileUtil.writeBytes(content, filePath);
        // 返回访问路径
        return config.getDomain() + "/" + targetPath;
        //return super.formatFileUrl(config.getDomain(), path);
    }

    @Override
    public void delete(String path, String type, String category) {
        String targetPath = getFilePath(path, type, category);
        String filePath = config.getBasePath() + "/" + targetPath;
        // 删除文件
        FileUtil.del(filePath);
    }

    @Override
    public byte[] getContent(String path) {
        String filePath = getFilePath(path, null, null);
        return FileUtil.readBytes(filePath);
    }

    private String getFilePath(String path, String type, String category) {
        // 格式路径
        String typePath = determineTypePath(type);
        // 日期路径
        SimpleDateFormat sdf = new SimpleDateFormat("ddyyMM");
        String datePath = "/" + sdf.format(new Date());
        // 拼接路径
        return category + typePath + datePath + "/" + path;
    }

    private static String determineTypePath(String type) {
        if (type != null) {
            if (type.contains("image")) {
                return "/image";
            } else if (type.contains("video")) {
                return "/video";
            } else if (type.contains("audio")) {
                return "/audio";
            } else if (type.contains("text")) {
                return "/text";
            } else if (type.contains("pdf")) {
                return "/pdf";
            } else if (type.contains("zip")) {
                return "/zip";
            } else if (type.contains("sheet")) {
                return "/xlsx";
            } else if (type.contains("dosexec")) {
                return "/exe";
            }
            // 可添加更多类型判断
        }
        // 默认路径
        return "/others";
    }


}
