package cn.iocoder.yudao.module.cms.controller.admin.resource;


import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.FileAttribute;
import cn.iocoder.yudao.module.cms.fixed.config.ResourceUploadAcceptSize;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.resource.FileHandlerService;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.RESOURCE_ACCEPT_SIZE_LIMIT;

@Tag(name = "管理后台 - CMS资源")
@RestController
@RequestMapping("/cms/resource")
@Validated
@RequiredArgsConstructor
public class CmsResourceController {

    private final CmsResourceService resourceService;

    private final FileHandlerService fileHandlerService;

    private final CmsSiteService siteService;


    @GetMapping("/types")
    @Operation(summary = "获取资源类型")
    @PreAuthorize("@ss.hasPermission('cms:resource:query')")
    public CommonResult<List<Map<String, String>>> getResourceTypes() {
        if (ContentCoreUtils.getResourceTypes().isEmpty()) {
            return success(new ArrayList<>());
        }
        List<Map<String, String>> list = ContentCoreUtils.getResourceTypes().stream()
                .map(rt -> Map.of(
                        "id", rt.getId(),
                        "name", rt.getName(),
                        "accepts", StringUtils.join(rt.getUsableSuffix(), ","))
                ).toList();
        return success(list);
    }

    @PutMapping("/update")
    @Operation(summary = "更新CMS资源")
    @PreAuthorize("@ss.hasPermission('cms:resource:update')")
    public CommonResult<Boolean> updateResource(@Valid @RequestBody CmsResourceSaveReqVO updateReqVO) {
        resourceService.updateResource(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除CMS资源")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:resource:delete')")
    public CommonResult<Boolean> deleteResource(@RequestParam("ids") @NotEmpty List<Long> ids) {
        Long siteId = ServletUtils.getCurrentSite();
        resourceService.deleteResource(ids, siteId);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得CMS资源")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:resource:query')")
    public CommonResult<CmsResourceRespVO> getResource(@RequestParam("id") Long id) {
        CmsResourceDO resource = resourceService.getResource(id);
        return success(BeanUtils.toBean(resource, CmsResourceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得CMS素材库分页")
    @PreAuthorize("@ss.hasPermission('cms:resource:query')")
    public CommonResult<PageResult<CmsResourceRespVO>> getResourcePage(@Valid CmsResourcePageReqVO pageReqVO) {
        if(!IdUtils.validate(pageReqVO.getSiteId())) {
            pageReqVO.setSiteId(ServletUtils.getCurrentSite());
        }
        if (Boolean.TRUE.equals(pageReqVO.getOwner())) {
            Long userId = getLoginUserId();
            pageReqVO.setCreator(String.valueOf(userId));
        }
        PageResult<CmsResourceDO> pageResult = resourceService.getResourcePage(pageReqVO);
        if (CollUtil.isNotEmpty(pageResult.getList())) {
            pageResult.getList().forEach(r -> {
                IResourceType rt = ContentCoreUtils.getResourceType(r.getResourceType());
                r.setResourceTypeName(rt.getName());
                r.setFileSizeName(FileUtils.byteCountToDisplaySize(r.getFileSize()));
            });
        }
        return success(BeanUtils.toBean(pageResult, CmsResourceRespVO.class));
    }


    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "后端上传文件")
    public CommonResult<CmsResourceRespVO> uploadFile(@Valid ResourceUploadReqVO uploadReqVO) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        // 文件大小校验
        Long acceptSize = ResourceUploadAcceptSize.getValue();
        if (file.getSize() > acceptSize) {
            throw exception(RESOURCE_ACCEPT_SIZE_LIMIT);
        }
        uploadReqVO.setSiteId(ServletUtils.getCurrentSite());
        CmsResourceDO resource = resourceService.addResource(uploadReqVO);
        CmsResourceRespVO respVO = BeanUtils.toBean(resource, CmsResourceRespVO.class);
        respVO.setFileSizeName(FileUtils.byteCountToDisplaySize(resource.getFileSize()));
        Object propertiesObj = resource.getProperties();
        if (propertiesObj != null) {
            String text = propertiesObj instanceof String ? (String) propertiesObj : JsonUtils.toJsonString(propertiesObj);
            Map<String, Object> propertiesMap = JsonUtils.parseMap(text, new TypeReference<Map<String, Object>>(){});
            respVO.setProperty(propertiesMap);
        }
        return success(respVO);
    }

    @GetMapping("/downlad/{resourceId}")
    @Operation(summary = "下载文件")
    @PreAuthorize("@ss.hasPermission('cms:resource:download')")
    public void downloadResourceFile(@PathVariable Long resourceId, HttpServletResponse response) throws Exception {
        CmsResourceDO resource = this.resourceService.getResource(resourceId);
        this.resourceService.downloadResource(resource, response);
    }

    @GetMapping("/preview/{resourceId}")
    @Operation(summary = "预览文件")
    public CommonResult<CmsResourcePreviewRespVO> getPdfPageByImg(@PathVariable Long resourceId,
                                               @RequestParam(defaultValue = "all") String page,
                                                                  HttpServletRequest req) {
        CmsResourceDO resource = this.resourceService.getResource(resourceId);
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);

        FileAttribute fileAttribute = fileHandlerService.getFileAttribute(resource, site, req);
        return success(this.resourceService.previewResourceByImg(fileAttribute, page));
    }

}