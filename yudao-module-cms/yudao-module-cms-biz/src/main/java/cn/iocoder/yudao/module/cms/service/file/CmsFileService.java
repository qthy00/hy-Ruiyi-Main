package cn.iocoder.yudao.module.cms.service.file;

import cn.hutool.core.lang.tree.TreeNode;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileAddDTO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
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
     * @param site
     * @return
     */
    List<TreeNode<String>> getSiteDirectoryTreeData(CmsSiteDO site);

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
     * @param site
     * @param filePath
     * @param rename
     * @return
     * @throws IOException
     */
    void renameFile(CmsSiteDO site, String filePath, String rename) throws IOException;

    /**
     * 新建文件
     *
     * @param site
     * @param dto
     * @return
     * @throws IOException
     */
    void addFile(CmsSiteDO site, CmsFileAddDTO dto) throws IOException;

    /**
     * 读取文件内容
     *
     * @param site
     * @param filePath
     * @return
     * @throws IOException
     */
    String readFile(CmsSiteDO site, String filePath) throws IOException;

    /**
     * 修改文件内容
     *
     * @param site
     * @param filePath
     * @param fileContent
     * @return
     * @throws IOException
     */
    void editFile(CmsSiteDO site, String filePath, String fileContent) throws IOException;

    /**
     * 删除文件
     *
     * @param filePathArr
     * @return
     * @throws IOException
     */
    void deleteFiles(CmsSiteDO site, String[] filePathArr) throws IOException;

    /**
     * 上传文件到站点指定目录
     *
     * @param site
     * @param dir
     * @param file
     * @throws IOException
     */
    void uploadFile(CmsSiteDO site, String dir, MultipartFile file) throws IOException;
}
