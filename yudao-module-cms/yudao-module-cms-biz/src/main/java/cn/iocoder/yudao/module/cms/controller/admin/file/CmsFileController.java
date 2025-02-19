package cn.iocoder.yudao.module.cms.controller.admin.file;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.file.vo.CmsFileRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.file.CmsFileService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotEmpty;
import org.checkerframework.checker.units.qual.N;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    @Parameter(name = "filePath", description = "文件路径", required = true)
    @Parameter(name = "fileName", description = "文件名", required = false)
    public CommonResult<List<CmsFileRespVO>> getFileList(@RequestParam("filePath") @NotEmpty String filePath,
                                                         @RequestParam(value = "fileName", required = false, defaultValue = "") String fileName) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = cmsSiteService.getCurrentSite(siteId);
        return success(fileService.getSiteFileList(site, filePath, fileName));
    }
}
