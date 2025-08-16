package cn.iocoder.yudao.module.cms.controller.admin.file;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.TreeNode;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileAddVO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.FileDeleteVO;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.FileOperateVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.file.CmsFileService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description 文件管理
 * @date 2025/2/18 18:34
 **/
@Tag(name = "管理后台 - CMS文件管理")
@RestController
@RequestMapping("/cms/file")
@Validated
public class CmsFileController {
    @Resource
    private CmsSiteService cmsSiteService;
    @Resource
    private CmsFileService fileService;

    /**
     * 查询文件列表
     *
     * @param filePath 文件目录路径
     * @param fileName 文件名
     */
    @GetMapping("/list")
    @Operation(summary = "获取文件列表")
    @PreAuthorize("@ss.hasPermission('cms:file:query')")
    @Parameter(name = "filePath", description = "文件路径", required = true)
    @Parameter(name = "fileName", description = "文件名", required = false)
    public CommonResult<List<CmsFileRespVO>> getFileList(@RequestParam("filePath") @NotEmpty String filePath,
                                                         @RequestParam(value = "fileName", required = false, defaultValue = "") String fileName) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = cmsSiteService.getCurrentSite(siteId);
        return success(fileService.getSiteFileList(site, filePath, fileName));
    }

    /**
     * 获取目录树数据
     */
    @GetMapping("/directory-tree")
    @Operation(summary = "获取目录树数据")
    @PreAuthorize("@ss.hasPermission('cms:file:query')")
    public CommonResult<?> getDirectoryTree() {
        Long siteId = ServletUtils.getCurrentSite();
        List<TreeNode<String>> list = this.fileService.getSiteDirectoryTreeData(siteId);
        return success(Map.of("tree", list, "resourceRoot", CmsConfig.getResourceRoot()));
    }

    /**
     * 新建文件
     *
     * @param reqVO
     * @return
     * @throws IOException
     */
    @PostMapping("/add")
    @Operation(summary = "新建文件")
    @PreAuthorize("@ss.hasPermission('cms:file:create')")
    public CommonResult<Boolean> addFile(@RequestBody @Validated CmsFileAddVO reqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.fileService.addFile(siteId, reqVO);
        return success(true);
    }

    /**
     * 重命名文件
     *
     * @param reqVO
     * @return
     * @throws IOException
     */
    @PostMapping("/rename")
    @Operation(summary = "重命名文件")
    @PreAuthorize("@ss.hasPermission('cms:file:update')")
    public CommonResult<Boolean> renameFile(@RequestBody @Validated CmsFileAddVO reqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.fileService.renameFile(siteId, reqVO.getDir(), reqVO.getFileName());
        return success(true);
    }
    

    /**
     * 上传文件
     *
     * @param dir
     * @param multipartFile
     * @return
     * @throws IOException
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    @PreAuthorize("@ss.hasPermission('cms:file:create')")
    @Parameters({
            @Parameter(name = "dir", description = "文件目录路径", required = true),
            @Parameter(name = "file", description = "文件", required = true)
    })
    public CommonResult<Boolean> uploadFile(@RequestParam("dir") @NotEmpty String dir,
                                            @RequestParam("file") @NotNull MultipartFile multipartFile) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.fileService.uploadFile(siteId, dir, multipartFile);
        return success(true);
    }

    /**
     * 读取文件内容
     *
     * @param path 文件路径
     * @return
     * @throws IOException
     */
    @GetMapping("/read")
    @Operation(summary = "读取文件")
    @PreAuthorize("@ss.hasPermission('cms:file:query')")
    public CommonResult<String> readFile(@RequestParam("path") @NotEmpty String path) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        String content = this.fileService.readFile(siteId, path);
        return success(content);
    }

    /**
     * 修改文件内容
     */
    @PostMapping("/edit")
    @Operation(summary = "修改文件")
    @PreAuthorize("@ss.hasPermission('cms:file:update')")
    public CommonResult<Boolean> editFile(@RequestBody FileOperateVO reqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.fileService.editFile(siteId, reqVO.getFilePath(), reqVO.getFileContent());
        return success(true);
    }

    /**
     * 删除文件
     */
    @PostMapping("/delete")
    @Operation(summary = "删除文件")
    @PreAuthorize("@ss.hasPermission('cms:file:delete')")
    public CommonResult<Boolean> deleteFile(@RequestBody FileDeleteVO reqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.fileService.deleteFiles(siteId, reqVO.getPaths());
        return success(true);
    }


}
