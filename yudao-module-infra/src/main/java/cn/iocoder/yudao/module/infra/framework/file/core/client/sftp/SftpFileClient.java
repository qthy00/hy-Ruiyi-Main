package cn.iocoder.yudao.module.infra.framework.file.core.client.sftp;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.ssh.Sftp;
import cn.iocoder.yudao.framework.common.util.io.FileUtils;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadRespVO;
import cn.iocoder.yudao.module.infra.framework.file.core.client.AbstractFileClient;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Sftp 文件客户端
 *
 * @author 芋道源码
 */
public class SftpFileClient extends AbstractFileClient<SftpFileClientConfig> {

    private Sftp sftp;

    public SftpFileClient(Long id, SftpFileClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
         //补全风格。例如说 Linux 是 /，Windows 是 \
        // if (!config.getBasePath().endsWith(File.separator)) {
        //    config.setBasePath(config.getBasePath() + File.separator);
        //}
        if (!config.getBasePath().endsWith("/")) {
            config.setBasePath(config.getBasePath() + "/");
        }
        // 初始化 Ftp 对象
        this.sftp = new Sftp(config.getHost(), config.getPort(), config.getUsername(), config.getPassword());
    }

    @Override
    public String uploadBak(byte[] content, String path, String type, String category) {
        // 创建目录
        String targetPath = super.getCommonFilePath(path, type, category);
        // 执行写入
        String filePath = config.getBasePath() + targetPath;
        String remoteDir = config.getBasePath() + getRemoteDir(type, category);
        //filePath = getFilePath(path);
        File file = FileUtils.createTempFile(content);
        // 确保远程路径存在
        createRemoteDirIfNotExists(remoteDir);
        sftp.upload(filePath, file);
        // 拼接返回路径
        return config.getDomain() + targetPath;
    }

    @Override
    public FileUploadRespVO upload(byte[] content, String path, String type, String category) {
        // 创建目录
        String targetPath = super.getCommonFilePath(path, type, category);
        // 执行写入
        String filePath = config.getBasePath() + targetPath;
        String remoteDir = config.getBasePath() + getRemoteDir(type, category);
        //filePath = getFilePath(path);
        File file = FileUtils.createTempFile(content);
        // 确保远程路径存在
        createRemoteDirIfNotExists(remoteDir);
        sftp.upload(filePath, file);
        // 返回
        return new FileUploadRespVO().setPath(filePath).setUrl(config.getDomain() + targetPath);
    }


    @Override
    public void uploadForSpider(byte[] content, String path, String name) {

        File file = FileUtils.createTempFile(content);
        String filePath = path + "/" + name;
        // 确保远程路径存在
        createRemoteDirIfNotExists(path);
        sftp.upload(filePath, file);
    }

    @Override
    public void delete(String path, String type, String category) {
        sftp.delFile(path);
    }

    @Override
    public byte[] getContent(String path) {
        String filePath = super.getCommonFilePath(path, null, null);
        File destFile = FileUtils.createTempFile();
        reconnectIfTimeout();
        sftp.download(filePath, destFile);
        return FileUtil.readBytes(destFile);
    }

    private String getFilePath(String path) {
        return config.getBasePath() + path;
    }

    private String getRemoteDir(String type, String category) {
        if (category == null || category.isBlank()) {
            category = "";
        }
        // 格式路径
        String typePath = super.determineTypePath(type);
        // 日期路径
        SimpleDateFormat sdf = new SimpleDateFormat("ddyyMM");
        String datePath = "/" + sdf.format(new Date());
        // 拼接路径
        return category + typePath + datePath;
    }


    private void createRemoteDirIfNotExists(String filePath) {
        // 去除可能的路径末尾的斜杠
        filePath = StrUtil.removeSuffix(filePath, "/");
        // 分割路径
        String[] folders = filePath.split("/");
        // 创建目录
        StringBuilder fullPath = new StringBuilder("/");
        for (String folder : folders) {
            if (StrUtil.isEmpty(folder)) {
                continue;
            }
            fullPath.append(folder).append("/");

            // 判断文件夹是否存在
            List<String> ls = sftp.ls(fullPath.toString());

            if (ls == null || ls.isEmpty()) {
                sftp.mkdir(fullPath.toString());
            }
        }
    }

    private synchronized void reconnectIfTimeout() {
        sftp.reconnectIfTimeout();
    }
}
