package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/18 21:21
 **/
@Tag(name = "管理后台 - 软件类资讯表 - 正常信息")
@RestController
@RequestMapping("/cms/content")
@Validated
public class CmsContentController {

    @Resource
    private CmsContentService cmsContentService;

    @PostMapping("/create")
    @Operation(summary = "创建软件类资讯表 - 正常信息")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    public CommonResult<Long> createInfoNewsSoftPublish(@Valid @RequestBody CmsContentNewsSaveReqVO createReqVO) {
        return success(cmsContentService.createInfoNewsSoftPublish(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新软件类资讯表 - 正常信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateInfoNewsSoftPublish(@Valid @RequestBody CmsContentNewsSaveReqVO updateReqVO) {
        cmsContentService.updateInfoNewsSoftPublish(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除软件类资讯表 - 正常信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteInfoNewsSoftPublish(@RequestParam("id") Long id) {
        cmsContentService.deleteInfoNewsSoftPublish(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得软件类资讯表 - 正常信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<CmsContentRespVO> getInfoNewsSoftPublish(@RequestParam("id") Long id, @RequestParam("tableName") String tableName) {
        CmsContentDO infoNewsSoftPublish = cmsContentService.getContentDetail(id, tableName);
        return success(BeanUtils.toBean(infoNewsSoftPublish, CmsContentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得软件类资讯表 - 正常信息分页")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<CmsContentRespVO>> getContentPage(@Valid CmsContentPageReqVO pageReqVO) {

        PageResult<CmsContentDO> pageResult = cmsContentService.getContentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsContentRespVO.class));
    }

    //@GetMapping("/export-excel")
    //@Operation(summary = "导出软件类资讯表 - 正常信息 Excel")
    //@PreAuthorize("@ss.hasPermission('cms:content:export')")
    //@ApiAccessLog(operateType = EXPORT)
    //public void exportInfoNewsSoftPublishExcel(@Valid CmsContentPageReqVO pageReqVO,
    //          HttpServletResponse response) throws IOException {
    //    pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
    //    List<CmsContentDO> list = cmsContentService.getInfoNewsSoftPublishPage(pageReqVO).getList();
    //    // 导出 Excel
    //    ExcelUtils.write(response, "软件类资讯表 - 正常信息.xls", "数据", CmsContentRespVO.class,
    //                    BeanUtils.toBean(list, CmsContentRespVO.class));
    //}

}