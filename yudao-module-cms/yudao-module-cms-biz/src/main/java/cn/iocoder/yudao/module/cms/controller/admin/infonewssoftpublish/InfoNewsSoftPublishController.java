package cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish;

import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishSaveReqVO;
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

import cn.iocoder.yudao.module.cms.dal.dataobject.infonewssoftpublish.InfoNewsSoftPublishDO;
import cn.iocoder.yudao.module.cms.service.infonewssoftpublish.InfoNewsSoftPublishService;

@Tag(name = "管理后台 - 软件类资讯表 - 正常信息")
@RestController
@RequestMapping("/cms/info-news-soft-publish")
@Validated
public class InfoNewsSoftPublishController {

    @Resource
    private InfoNewsSoftPublishService infoNewsSoftPublishService;

    @PostMapping("/create")
    @Operation(summary = "创建软件类资讯表 - 正常信息")
    @PreAuthorize("@ss.hasPermission('cms:info-news-soft-publish:create')")
    public CommonResult<Long> createInfoNewsSoftPublish(@Valid @RequestBody InfoNewsSoftPublishSaveReqVO createReqVO) {
        return success(infoNewsSoftPublishService.createInfoNewsSoftPublish(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新软件类资讯表 - 正常信息")
    @PreAuthorize("@ss.hasPermission('cms:info-news-soft-publish:update')")
    public CommonResult<Boolean> updateInfoNewsSoftPublish(@Valid @RequestBody InfoNewsSoftPublishSaveReqVO updateReqVO) {
        infoNewsSoftPublishService.updateInfoNewsSoftPublish(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除软件类资讯表 - 正常信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:info-news-soft-publish:delete')")
    public CommonResult<Boolean> deleteInfoNewsSoftPublish(@RequestParam("id") Long id) {
        infoNewsSoftPublishService.deleteInfoNewsSoftPublish(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得软件类资讯表 - 正常信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:info-news-soft-publish:query')")
    public CommonResult<InfoNewsSoftPublishRespVO> getInfoNewsSoftPublish(@RequestParam("id") Long id) {
        InfoNewsSoftPublishDO infoNewsSoftPublish = infoNewsSoftPublishService.getInfoNewsSoftPublish(id);
        return success(BeanUtils.toBean(infoNewsSoftPublish, InfoNewsSoftPublishRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得软件类资讯表 - 正常信息分页")
    @PreAuthorize("@ss.hasPermission('cms:info-news-soft-publish:query')")
    public CommonResult<PageResult<InfoNewsSoftPublishRespVO>> getInfoNewsSoftPublishPage(@Valid InfoNewsSoftPublishPageReqVO pageReqVO) {
        PageResult<InfoNewsSoftPublishDO> pageResult = infoNewsSoftPublishService.getInfoNewsSoftPublishPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InfoNewsSoftPublishRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出软件类资讯表 - 正常信息 Excel")
    @PreAuthorize("@ss.hasPermission('cms:info-news-soft-publish:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportInfoNewsSoftPublishExcel(@Valid InfoNewsSoftPublishPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<InfoNewsSoftPublishDO> list = infoNewsSoftPublishService.getInfoNewsSoftPublishPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "软件类资讯表 - 正常信息.xls", "数据", InfoNewsSoftPublishRespVO.class,
                        BeanUtils.toBean(list, InfoNewsSoftPublishRespVO.class));
    }

}