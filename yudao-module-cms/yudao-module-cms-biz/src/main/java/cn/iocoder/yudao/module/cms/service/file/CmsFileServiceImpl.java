package cn.iocoder.yudao.module.cms.service.file;

import cn.hutool.core.lang.tree.TreeNode;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileAddDTO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.utils.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.FILE_PATH_PARAM_ERROR;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 18:45
 **/
@Service
@Validated
@Slf4j
public class CmsFileServiceImpl implements CmsFileService{

    @Resource
    private CmsPublishPipeService publishPipeService;

    /**
     * 可在线编辑的文件类型
     */
    public static final List<String> EDITABLE_FILE_TYPE = List.of("txt", "shtml", "html", "htm", "js", "css");

    @Override
    public List<TreeNode<String>> getSiteDirectoryTreeData(CmsSiteDO site) {
        List<TreeNode<String>> list = new ArrayList<>();
        // 资源目录
        File siteResourceRoot = new File(SiteUtils.getSiteResourceRoot(site));
        FileExUtils.mkdirs(siteResourceRoot.getAbsolutePath());

        list.add(new TreeNode<>(siteResourceRoot.getName(), "", siteResourceRoot.getName(), true));
        // 发布通道目录
        //this.publishPipeService.getAllPublishPipes(site.getId()).forEach(publishPipe -> {
        //    File siteRoot = new File(SiteUtils.getSiteRoot(site, publishPipe.getCode()));
        //    FileExUtils.mkdirs(siteRoot.getAbsolutePath());
        //    list.add(new TreeNode<>(siteRoot.getName(), "", siteRoot.getName(), true));
        //});
        list.forEach(this::loadChildrenDirectories);
        return list;
    }

    private void loadChildrenDirectories(TreeNode<String> node) {
        File root = new File(CmsConfig.getResourceRoot() + node.getId());
        File[] listFiles = root.listFiles();
        if (Objects.isNull(listFiles)) {
            return;
        }
        for (File file : listFiles) {
            //if (file.isDirectory()) {
            //    String id = node.getId() + StrUtils.SLASH + file.getName();
            //    if (Objects.isNull(node.getChildren())) {
            //        node.setChildren(new ArrayList<>());
            //    }
            //    TreeNode<String> child = new TreeNode<>(id, node.getId(), file.getName(), false);
            //    node.getChildren().add(child);
            //    loadChildrenDirectories(child);
            //}
        }
    }

    @Override
    public List<CmsFileRespVO> getSiteFileList(CmsSiteDO site, String dirPath, String filterFilename) {
        String path = FileExUtils.normalizePath(dirPath);
        String root = CmsConfig.getResourceRoot();
        File file = new File(root + path);
        if (!file.exists() || !file.isDirectory()) {
            throw exception(FILE_PATH_PARAM_ERROR, dirPath);
        }
        List<CmsFileRespVO> list = new ArrayList<>();
        File[] listFiles;
        if (StringUtils.isEmpty(dirPath) || dirPath.equals("/")) {
            // 返回站点资源及发布通道目录
            List<CmsPublishPipeDO> allPublishPipes = this.publishPipeService.getAllPublishPipes(site.getId());
            listFiles = new File[allPublishPipes.size() + 1];
            listFiles[0] = new File(SiteUtils.getSiteResourceRoot(site));
            for (int i = 0; i < allPublishPipes.size(); i++) {
                listFiles[i + 1] = new File(SiteUtils.getSiteRoot(site, allPublishPipes.get(i).getCode()));
            }
        } else {
            // 返回指定目录文件
            listFiles = file.listFiles((dir, name) -> {
                if (StringUtils.isNotEmpty(filterFilename)) {
                    return name.contains(filterFilename);
                }
                return true;
            });
        }
        if (listFiles != null) {
            for (int i = 0; i < listFiles.length &&  i < 1000; i++) {
                // 最多显示1000个文件
                File f = listFiles[i];
                String filePath = FileExUtils.normalizePath(f.getAbsolutePath());
                CmsFileRespVO vo = new CmsFileRespVO();
                vo.setFilePath(filePath.substring(root.length()));
                vo.setFileName(f.getName());
                vo.setIsDirectory(f.isDirectory());
                vo.setFileSize(f.length());
                vo.setModifyTime(DateUtils.epochMilliToLocalDateTime(f.lastModified()));
                if (f.isFile()) {
                    String fileType = FileExUtils.getExtension(f.getName());
                    vo.setCanEdit(EDITABLE_FILE_TYPE.contains(fileType));
                }
                list.add(vo);
            }
        }
        list.sort((f1, f2) -> {
            if (f2.getIsDirectory() && !f1.getIsDirectory()) {
                return 1;
            } else if (f1.getIsDirectory() && !f2.getIsDirectory()) {
                return -1;
            }
            return f1.getFileName().compareTo(f2.getFileName());
        });
        return list;
    }

    @Override
    public void renameFile(CmsSiteDO site, String filePath, String rename) throws IOException {
        this.checkFileType(rename);

        String path = FileExUtils.normalizePath(filePath);
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        this.checkSiteDirectory(site, filePath);

        String root = CmsConfig.getResourceRoot();
        File file = new File(root + path);
        //Assert.isTrue(file.exists(), ContentCoreErrorCode.FILE_NOT_EXIST::exception);

        String dest = root + StringUtils.substringBeforeLast(path, "/") + "/" + rename;
        File destFile = new File(dest);
        //Assert.isFalse(destFile.exists(), ContentCoreErrorCode.FILE_ALREADY_EXISTS::exception);

        if (file.isDirectory()) {
            FileUtils.moveDirectory(file, destFile);
        } else {
            this.checkFileType(rename);
            FileUtils.moveFile(file, destFile);
        }
    }

    @Override
    public void addFile(CmsSiteDO site, CmsFileAddDTO dto) throws IOException {
        this.checkFileType(dto.getFileName());

        String dir = dto.getDir();
        dir = FileExUtils.normalizePath(dir);
        if (dir.startsWith("/")) {
            dir = dir.substring(1);
        }
        dir = StringUtils.appendIfMissing(dir, "/");
        this.checkSiteDirectory(site, dir);
        if (!dto.getIsDirectory()) {
            this.checkFileType(dto.getFileName());
        }

        String root = CmsConfig.getResourceRoot();
        File file = new File(root + dir + dto.getFileName());
        //Assert.isFalse(file.exists(), ContentCoreErrorCode.FILE_ALREADY_EXISTS::exception);

        if (dto.getIsDirectory()) {
            FileExUtils.mkdirs(file.getAbsolutePath());
        } else {
            FileExUtils.mkdirs(file.getParentFile().getAbsolutePath());
            FileUtils.writeStringToFile(file, StringUtils.EMPTY, StandardCharsets.UTF_8);
        }
    }

    @Override
    public String readFile(CmsSiteDO site, String filePath) throws IOException {
        String path = FileExUtils.normalizePath(filePath);
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        this.checkSiteDirectory(site, path);
        if (!EDITABLE_FILE_TYPE.contains(FileExUtils.getExtension(path))) {
            //throw ContentCoreErrorCode.NOT_EDITABLE_FILE.exception();
        }
        String root = CmsConfig.getResourceRoot();
        File file = new File(root + path);
        //Assert.isTrue(file.exists(), ContentCoreErrorCode.FILE_NOT_EXIST::exception);

        return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
    }

    @Override
    public void editFile(CmsSiteDO site, String filePath, String fileContent) throws IOException {
        String path = FileExUtils.normalizePath(filePath);
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        this.checkSiteDirectory(site, path);
        if (!EDITABLE_FILE_TYPE.contains(FileExUtils.getExtension(path))) {
            //throw ContentCoreErrorCode.NOT_EDITABLE_FILE.exception();
        }
        String root = CmsConfig.getResourceRoot();
        File file = new File(root + path);
        //Assert.isTrue(file.exists(), ContentCoreErrorCode.FILE_NOT_EXIST::exception);

        FileUtils.writeStringToFile(file, fileContent, StandardCharsets.UTF_8);
    }

    @Override
    public void deleteFiles(CmsSiteDO site, String[] filePathArr) throws IOException {
        String root = CmsConfig.getResourceRoot();
        for (String filePath : filePathArr) {
            String path = FileExUtils.normalizePath(filePath);
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            this.checkSiteDirectory(site, path);
            File file = new File(root + path);
            if (file.isDirectory()) {
                FileUtils.deleteDirectory(file);
            } else {
                FileUtils.delete(file);
            }
        }
    }

    @Override
    public void uploadFile(CmsSiteDO site, String dir, MultipartFile file) throws IOException {
        dir = FileExUtils.normalizePath(dir);
        if (dir.startsWith("/")) {
            dir = dir.substring(1);
        }
        dir = StringUtils.appendIfMissing(dir, "/");
        this.checkSiteDirectory(site, dir);
        this.checkFileType(file.getOriginalFilename());

        String resourceRoot = CmsConfig.getResourceRoot();
        FileUtils.writeByteArrayToFile(new File(resourceRoot + dir + file.getOriginalFilename()), file.getBytes());
    }

    /**
     * 校验上传文件类型
     *
     * @param ext
     */
    private void checkFileType(String ext) {
        //if (AllowUploadFileType.isAllow(ext)) {
        //    return;
        //}
        //throw ContentCoreErrorCode.NOT_ALLOW_FILE_TYPE.exception(ext);
    }

    /**
     * 判断上传目录是否是站点相关目录：站点资源目录、站点发布通道目录
     *
     * @param site
     * @param path 站点相关目录子路径，如果是目录必须以/结尾
     * @return
     */
    private void checkSiteDirectory(CmsSiteDO site, String path) {
        if (path.contains("/")) {
            path = StringUtils.substringBefore(path, "/");
        }
        if (StringUtils.isNotEmpty(path)) {
            if (path.equals(site.getPath())) {
                return;
            }
            List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(site.getId());
            for (CmsPublishPipeDO publishPipe : publishPipes) {
                if (path.equals(site.getPath() + "_" + publishPipe.getCode())) {
                    return;
                }
            }
        }
        //throw ContentCoreErrorCode.SITE_FILE_OP_ERR.exception(path);
    }
}
