package cn.iocoder.yudao.module.cms.service.file;


import cn.iocoder.yudao.framework.common.pojo.TreeNode;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileAddVO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 18:35
 **/
public interface CmsFileService {
    /**
     * 获取站点目录树
     *
     * @param siteId
     * @return
     */
    List<TreeNode<String>> getSiteDirectoryTreeData(Long siteId);

    /**
     * 获取站点指定目录下的文件
     *
     * @param site
     * @param dirPath
     * @param filterFilename
     * @return
     */
    List<CmsFileRespVO> getSiteFileList(CmsSiteDO site, String dirPath, String filterFilename);

    /**
     * 重命名文件
     *
     * @param siteId 站点ID
     * @param filePath 文件路径
     * @param rename 重命名
     * @return
     * @throws IOException
     */
    void renameFile(Long siteId, String filePath, String rename) throws IOException;

    /**
     * 新建文件
     *
     * @param siteId 站点ID
     * @param dto
     * @return
     * @throws IOException
     */
    void addFile(Long siteId, CmsFileAddVO dto) throws IOException;

    /**
     * 读取文件内容
     *
     * @param siteId 站点ID
     * @param filePath
     * @return
     * @throws IOException
     */
    String readFile(Long siteId, String filePath) throws IOException;

    /**
     * 修改文件内容
     *
     * @param siteId 站点ID
     * @param filePath
     * @param fileContent
     * @return
     * @throws IOException
     */
    void editFile(Long siteId, String filePath, String fileContent) throws IOException;

    /**
     * 删除文件
     *
     * @param filePathArr 文件路径
     * @return
     * @throws IOException
     */
    void deleteFiles(Long siteId, @NotEmpty List<String> filePathArr) throws IOException;


    /**
     * 上传文件到站点指定目录
     *
     * @param siteId
     * @param dir
     * @param file
     * @throws IOException
     */
    void uploadFile(Long siteId, String dir, MultipartFile file) throws IOException;


}
