package cn.iocoder.yudao.module.cms.controller.admin.resource;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.fixed.config.ResourceUploadAcceptSize;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FileUploadReqVO;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;


import jakarta.validation.*;
import jakarta.servlet.http.*;

import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import static cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "管理后台 - CMS资源")
@RestController
@RequestMapping("/cms/resource")
@Validated
@RequiredArgsConstructor
public class CmsResourceController {

    private final CmsResourceService resourceService;


    @GetMapping("/types")
    @Operation(summary = "获取资源类型")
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

    @PostMapping("/create")
    @Operation(summary = "创建CMS资源")
    @PreAuthorize("@ss.hasPermission('cms:resource:create')")
    public CommonResult<CmsResourceDO> createResource(@Valid ResourceUploadReqVO uploadReqVO) throws IOException, NoSuchAlgorithmException {
        MultipartFile file = uploadReqVO.getFile();
        // 文件大小校验
        Long acceptSize = ResourceUploadAcceptSize.getValue();
        if (file.getSize() > acceptSize) {
            throw exception(RESOURCE_ACCEPT_SIZE_LIMIT);
        }
        Long siteId = ServletUtils.getCurrentSite();
        uploadReqVO.setSiteId(siteId);
        CmsResourceDO resource = this.resourceService.addResource(uploadReqVO);
        return success(resource);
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
        if (pageReqVO.getOwner()) {
            Long userId = getLoginUserId();
            pageReqVO.setCreator(String.valueOf(userId));
        }
        PageResult<CmsResourceDO> pageResult = resourceService.getResourcePage(pageReqVO);
        if (CollUtil.isNotEmpty(pageResult.getList())) {
            pageResult.getList().forEach(r -> {
                IResourceType rt = ContentCoreUtils.getResourceType(r.getResourceType());
                r.setResourceTypeName(rt.getName());
                r.setSrc(r.getPath());
                r.setFileSizeName(FileUtils.byteCountToDisplaySize(r.getFileSize()));
            });
        }
        return success(BeanUtils.toBean(pageResult, CmsResourceRespVO.class));
    }


    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "后端上传文件")
    public CommonResult<CmsResourceDO> uploadFile(@Valid ResourceUploadReqVO uploadReqVO) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        // 文件大小校验
        Long acceptSize = ResourceUploadAcceptSize.getValue();
        if (file.getSize() > acceptSize) {
            throw exception(RESOURCE_ACCEPT_SIZE_LIMIT);
        }
        Long siteId = ServletUtils.getCurrentSite();
        uploadReqVO.setSiteId(siteId);
        CmsResourceDO resource = resourceService.addResource(uploadReqVO);
        resource.setSrc(resource.getPath());
        return success(resource);
    }

    @GetMapping("/downlad/{resourceId}")
    public void downloadResourceFile(@PathVariable Long resourceId, HttpServletResponse response) throws Exception {
        CmsResourceDO resource = this.resourceService.getResource(resourceId);
        this.resourceService.downloadResource(resource, response);
    }

}