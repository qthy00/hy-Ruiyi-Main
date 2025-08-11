package cn.iocoder.yudao.module.infra.service.file;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.api.file.dto.FilePropertiesVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileCreateReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import jakarta.validation.constraints.NotEmpty;

import java.io.IOException;
import java.io.InputStream;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * 文件 Service 接口
 *
 * @author 芋道源码
 */
public interface FileService {

    /**
     * 获得文件分页
     *
     * @param pageReqVO 分页查询
     * @return 文件分页
     */
    PageResult<FileMgrDO> getFilePage(FilePageReqVO pageReqVO);

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param name    文件名称
     * @param md5    文件路径
     * @param content 文件内容
     * @param category 文件类目
     * @return 文件路径
     */
    String createFile(String name, String md5, byte[] content, String category);
    FileMgrDO addFile(String name, byte[] content, String category, Long configId);

    /**
     * 创建文件
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFile(FileCreateReqVO createReqVO);

    FileUploadRespVO upload(Long configId, byte[] content, String path, String type, String category) throws Exception;


    void updateFileInfo(FileMgrDO waterFile);
    /**
     * 删除文件
     *
     * @param id 编号
     */
    void deleteFile(Long id) throws Exception;

    /**
     * 批量删除文件
     *
     * @param ids 编号列表
     */
    void deleteFileList(List<Long> ids) throws Exception;

    /**
     * 获得文件内容
     *
     * @param configId 配置编号
     * @param path     文件路径
     * @return 文件内容
     */
    byte[] getFileContent(Long configId, String path) throws Exception;
    InputStream getFileStream(Long configId, String path) throws Exception;


    /**
     * 生成文件预签名地址信息
     *
     * @param name      文件名
     * @param directory 目录
     * @return 预签名地址信息
     */
    FilePresignedUrlRespVO getFilePresignedUrl(@NotEmpty(message = "文件名不能为空") String name,
                                               String directory);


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
