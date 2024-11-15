package cn.iocoder.yudao.module.infra.framework.file.core.client;

import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadRespVO;
import cn.iocoder.yudao.module.infra.framework.file.core.client.s3.FilePresignedUrlRespDTO;

/**
 * 文件客户端
 *
 * @author 芋道源码
 */
public interface FileClient {

    /**
     * 获得客户端编号
     *
     * @return 客户端编号
     */
    Long getId();

    /**
     * 上传文件——备份
     *
     * @param content 文件流
     * @param path    相对路径
     * @param category    文件类目
     * @return 完整路径，即 HTTP 访问地址
     * @throws Exception 上传文件时，抛出 Exception 异常
     */
    String uploadBak(byte[] content, String path, String type, String category) throws Exception;

    /**
     * 上传文件
     *
     * @param content 文件流
     * @param path    相对路径
     * @param category    文件类目
     * @return 完整路径，即 HTTP 访问地址
     * @throws Exception 上传文件时，抛出 Exception 异常
     */
    FileUploadRespVO upload(byte[] content, String path, String type, String category) throws Exception;

    /**
     * 上传文件(主要用于爬虫)
     *
     * @param content 文件流
     * @param path    相对路径
     * @param name    文件名
     * @throws Exception 上传文件时，抛出 Exception 异常
     */
    default void uploadForSpider(byte[] content, String path, String name) throws Exception{
        throw new UnsupportedOperationException("不支持的操作");
    };

    /**
     * 删除文件
     *
     * @param path 相对路径
     * @throws Exception 删除文件时，抛出 Exception 异常
     */
    void delete(String path, String type, String category) throws Exception;

    /**
     * 获得文件的内容
     *
     * @param path 相对路径
     * @return 文件的内容
     */
    byte[] getContent(String path) throws Exception;

    /**
     * 获得文件预签名地址
     *
     * @param path 相对路径
     * @return 文件预签名地址
     */
    default FilePresignedUrlRespDTO getPresignedObjectUrl(String path) throws Exception {
        throw new UnsupportedOperationException("不支持的操作");
    }



}
