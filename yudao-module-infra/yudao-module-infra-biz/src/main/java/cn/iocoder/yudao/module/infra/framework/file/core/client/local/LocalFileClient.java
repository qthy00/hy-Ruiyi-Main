package cn.iocoder.yudao.module.infra.framework.file.core.client.local;

import cn.hutool.core.io.FileUtil;
import cn.hutool.log.Log;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadRespVO;
import cn.iocoder.yudao.module.infra.framework.file.core.client.AbstractFileClient;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class LocalFileClient extends AbstractFileClient<LocalFileClientConfig> {

    public LocalFileClient(Long id, LocalFileClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
        // 补全风格。例如说 Linux 是 /，Windows 是 \
        //if (!config.getBasePath().endsWith(File.separator)) {
        //    config.setBasePath(config.getBasePath() + File.separator);
        //}
        if (!config.getBasePath().endsWith("/")) {
            config.setBasePath(config.getBasePath() + "/");
        }
    }

    @Override
    public String uploadBak(byte[] content, String path, String type, String category) {
        // 创建目录
        String targetPath = super.getCommonFilePath(path, type, category);
        // 执行写入
        String filePath = config.getBasePath() + targetPath;
        FileUtil.writeBytes(content, filePath);
        // 返回访问路径
        return config.getDomain() + targetPath;
        //return super.formatFileUrl(config.getDomain(), path);
    }

    @Override
    public FileUploadRespVO upload(byte[] content, String path, String type, String category) {
        // 创建目录
        String targetPath = super.getCommonFilePath(path, type, category);
        // 执行写入
        String filePath = config.getBasePath() + targetPath;
        log.info("文件存储路径：{}",filePath);
        FileUtil.writeBytes(content, filePath);
        // 返回访问路径
        return new FileUploadRespVO().setPath(filePath).setUrl(config.getDomain() + targetPath);
    }


    @Override
    public void delete(String path, String type, String category) {
        String targetPath = super.getCommonFilePath(path, type, category);
        String filePath = config.getBasePath() + targetPath;
        // 删除文件
        FileUtil.del(filePath);
    }

    @Override
    public byte[] getContent(String path) {
        String filePath = super.getCommonFilePath(path, null, null);
        return FileUtil.readBytes(filePath);
    }


}
