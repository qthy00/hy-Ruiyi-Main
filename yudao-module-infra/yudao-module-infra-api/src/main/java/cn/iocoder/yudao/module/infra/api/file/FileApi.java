package cn.iocoder.yudao.module.infra.api.file;

import cn.iocoder.yudao.module.infra.api.file.dto.FilePropertiesVO;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * 文件 API 接口
 *
 * @author 芋道源码
 */
public interface FileApi {

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param content 文件内容
     * @return 文件路径
     */
    default String createFile(byte[] content) {
        return createFile(null, null, content);
    }

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param path 文件路径
     * @param content 文件内容
     * @return 文件路径
     */
    default String createFile(String path, byte[] content) {
        return createFile(null, path, content);
    }

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param name 文件名称
     * @param path 文件路径
     * @param content 文件内容
     * @return 文件路径
     */
    String createFile(String name, String path, byte[] content);

    void upload(Long configId, byte[] content, String path, String type, String category) throws Exception;


    /**
     * 使用文件路径读取文件。
     *
     * @param filePath 文件路径。
     * @return 文件内容。
     */
    List<String> readTextToList(String filePath);


    /**
     * 获得文件内容
     *
     * @param configId 配置编号
     * @param path     文件路径
     * @return 文件内容
     */
    byte[] getFileContent(Long configId, String path) throws Exception;


    /**
     * 下载文件
     *
     * @param uri      文件 URI
     * @param localPath 本地存储路径
     * @param name     文件名
     * @return 服务器文件路径
     */
    String downloadFile(String uri, String localPath, String name);
    String downloadFile(String uri, String localPath, String name, FilePropertiesVO properties) throws IOException, NoSuchAlgorithmException;
}
