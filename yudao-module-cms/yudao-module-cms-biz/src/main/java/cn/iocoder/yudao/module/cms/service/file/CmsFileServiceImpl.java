package cn.iocoder.yudao.module.cms.service.file;

import cn.iocoder.yudao.framework.common.pojo.TreeNode;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.fixed.config.AllowUploadFileType;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileAddVO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 18:45
 **/
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsFileServiceImpl implements CmsFileService{


    private final CmsPublishPipeService publishPipeService;

    private final CmsSiteService siteService;

    private static final int MAX_FILES = 1000;

    private static final String BAK_EXTENSION = ".bak.";

    /**
     * 可在线编辑的文件类型
     */
    public static final List<String> EDITABLE_FILE_TYPE = List.of("txt", "shtml", "html", "htm", "js", "css");

    @Override
    public List<TreeNode<String>> getSiteDirectoryTreeData(Long siteId) {
        CmsSiteDO site = siteService.getSite(siteId);
        List<TreeNode<String>> list = new ArrayList<>();
        // 资源目录
        File siteResourceRoot = new File(SiteUtils.getSiteResourceRoot(site));
        FileExUtils.mkdirs(siteResourceRoot.getAbsolutePath());

        list.add(new TreeNode<>(siteResourceRoot.getName(), "", siteResourceRoot.getName(), true));
        // 发布通道目录
        this.publishPipeService.getAllPublishPipes(site.getId()).forEach(publishPipe -> {
            File siteRoot = new File(SiteUtils.getSiteRoot(site, publishPipe.getCode()));
            FileExUtils.mkdirs(siteRoot.getAbsolutePath());
            list.add(new TreeNode<>(siteRoot.getName(), "", siteRoot.getName(), true));
        });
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
            if (file.isDirectory()) {
                String id = node.getId() + StrUtils.SLASH + file.getName();
                if (Objects.isNull(node.getChildren())) {
                    node.setChildren(new ArrayList<>());
                }
                TreeNode<String> child = new TreeNode<>(id, node.getId(), file.getName(), false);
                node.getChildren().add(child);
                loadChildrenDirectories(child);
            }
        }
    }


    @Override
    public List<CmsFileRespVO> getSiteFileList(CmsSiteDO site, String dirPath, String filterFilename) {
        String normalizedPath  = FileExUtils.normalizePath(dirPath);
        String resourceRoot  = CmsConfig.getResourceRoot();
        File baseDir = new File(resourceRoot + normalizedPath);

        if (!baseDir.exists() || !baseDir.isDirectory()) {
            throw exception(FILE_PATH_PARAM_ERROR, dirPath);
        }

        File[] files = getFilteredFiles(site, normalizedPath, baseDir, filterFilename);
        return Stream.of(files)
                .limit(MAX_FILES)
                .filter(file -> !file.getName().contains(BAK_EXTENSION))
                .map(file -> buildCmsFileVO(file, resourceRoot))
                .sorted(Comparator
                        .comparing(CmsFileRespVO::getIsDirectory, Comparator.reverseOrder())
                        .thenComparing(CmsFileRespVO::getFileName))
                .collect(Collectors.toList());
    }

    private File[] getFilteredFiles(CmsSiteDO site, String dirPath, File directory, String filterFilename) {
        if (dirPath.isEmpty() || dirPath.equals("/")) {
            List<CmsPublishPipeDO> publishPipes = publishPipeService.getAllPublishPipes(site.getId());
            List<File> files = new ArrayList<>();
            files.add(new File(SiteUtils.getSiteResourceRoot(site)));
            publishPipes.forEach(pipe ->
                    files.add(new File(SiteUtils.getSiteRoot(site, pipe.getCode())))
            );
            return files.toArray(new File[0]);
        }

        return directory.listFiles((dir, name) -> {
            File file = new File(dir, name);
            // 包括子目录
            return file.isDirectory() || (filterFilename == null || name.contains(filterFilename));
        });
    }

    private CmsFileRespVO buildCmsFileVO(File file, String rootPath) {
        CmsFileRespVO vo = new CmsFileRespVO();
        String normalizedFilePath = FileExUtils.normalizePath(file.getAbsolutePath());
        vo.setFilePath(normalizedFilePath.substring(rootPath.length()));
        vo.setFileName(file.getName());
        vo.setIsDirectory(file.isDirectory());
        vo.setFileSize(FileUtils.byteCountToDisplaySize(file.length()));
        vo.setModifyTime(DateUtils.epochMilliToLocalDateTime(file.lastModified()));
        if (file.isFile()) {
            String extension = FileExUtils.getExtension(file.getName());
            vo.setCanEdit(EDITABLE_FILE_TYPE.contains(extension));
        }
        return vo;
    }


    private int fileComparator(CmsFileRespVO f1, CmsFileRespVO f2) {
        if (f1.getIsDirectory() && !f2.getIsDirectory()) return -1;
        if (f2.getIsDirectory() && !f1.getIsDirectory()) return 1;
        return f1.getFileName().compareToIgnoreCase(f2.getFileName());
    }

    private File[] getFilteredFiles(File dir, String filter) {
        return dir.listFiles((d, name) -> StringUtils.isEmpty(filter) || name.contains(filter));
    }



    @Override
    public void renameFile(Long siteId, String filePath, String rename) throws IOException {
        CmsSiteDO site = siteService.getSite(siteId);
        String path = FileExUtils.normalizePath(filePath);
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        this.checkSiteDirectory(site, filePath);
        String root = CmsConfig.getResourceRoot();
        File file = new File(root + path);
        if(!file.exists()){
            throw exception(FILE_NOT_EXIST, filePath);
        }

        String dest = root + StringUtils.substringBeforeLast(path, "/") + "/" + rename;
        File destFile = new File(dest);
        if(destFile.exists()){
            throw exception(FILE_ALREADY_EXISTS);
        }

        if (file.isDirectory()) {
            FileUtils.moveDirectory(file, destFile);
        } else {
            this.checkFileType(rename);
            FileUtils.moveFile(file, destFile);
        }
    }

    @Override
    public void addFile(Long siteId, CmsFileAddVO reqVO) throws IOException {
        CmsSiteDO site = siteService.getSite(siteId);
        String dir = FileExUtils.normalizePath(reqVO.getDir());
        if (dir.startsWith("/")) {
            dir = dir.substring(1);
        }
        dir = StringUtils.appendIfMissing(dir, "/");
        this.checkSiteDirectory(site, dir);
        if (!reqVO.getIsDirectory()) {
            this.checkFileType(reqVO.getFileName());
        }

        String root = CmsConfig.getResourceRoot();
        File file = new File(root + dir + reqVO.getFileName());
        if(file.exists()){
            throw exception(FILE_ALREADY_EXISTS);
        }
        if (reqVO.getIsDirectory()) {
            FileExUtils.mkdirs(file.getAbsolutePath());
        } else {
            FileExUtils.mkdirs(file.getParentFile().getAbsolutePath());
            FileUtils.writeStringToFile(file, StringUtils.EMPTY, StandardCharsets.UTF_8);
        }
    }

    @Override
    public String readFile(Long siteId, String filePath) throws IOException {
        File file = getFileBySiteIdAndPath(siteId, filePath);
        return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
    }

    @Override
    public void editFile(Long siteId, String filePath, String fileContent) throws IOException {
        File file = getFileBySiteIdAndPath(siteId, filePath);
        FileUtils.writeStringToFile(file, fileContent, StandardCharsets.UTF_8);
    }

    private File getFileBySiteIdAndPath(Long siteId, String filePath) {
        CmsSiteDO site = siteService.getSite(siteId);
        String path = FileExUtils.normalizePath(filePath);
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        this.checkSiteDirectory(site, path);
        if (!EDITABLE_FILE_TYPE.contains(FileExUtils.getExtension(path))) {
            throw exception(NOT_EDITABLE_FILE);
        }
        String root = CmsConfig.getResourceRoot();
        File file = new File(root + path);
        if(!file.exists()){
            throw exception(FILE_NOT_EXIST);
        }
        return file;
    }



    @Override
    public void deleteFiles(Long siteId, List<String> filePathArr) throws IOException {
        CmsSiteDO site = siteService.getSite(siteId);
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
    public void uploadFile(Long siteId, String dir, MultipartFile file) throws IOException {
        CmsSiteDO site = siteService.getSite(siteId);
        dir = FileExUtils.normalizePath(dir);
        if (dir.startsWith("/")) {
            dir = dir.substring(1);
        }
        dir = StringUtils.appendIfMissing(dir, "/");
        this.checkSiteDirectory(site, dir);
        String resourceRoot = CmsConfig.getResourceRoot();

        this.checkFileType(file.getOriginalFilename());
        FileUtils.writeByteArrayToFile(new File(resourceRoot + dir + file.getOriginalFilename()), file.getBytes());

    }

    /**
     * 校验上传文件类型
     *
     * @param ext 文件类型
     */
    private void checkFileType(String ext) {
        if (AllowUploadFileType.isAllow(ext)) {
            return;
        }
        throw exception(NOT_ALLOW_FILE_TYPE, ext);
    }

    /**
     * 判断上传目录是否是站点相关目录：站点资源目录、站点发布通道目录
     *
     * @param site 站点信息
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
        throw exception(SITE_FILE_OP_ERR, path);
    }
}
