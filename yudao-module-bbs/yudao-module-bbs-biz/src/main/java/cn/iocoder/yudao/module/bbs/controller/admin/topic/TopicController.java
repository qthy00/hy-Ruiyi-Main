package cn.iocoder.yudao.module.bbs.controller.admin.topic;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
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

import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.module.bbs.service.topic.TopicService;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-11 2:26
 **/
@Tag(name = "管理后台 - 论坛话题")
@RestController
@RequestMapping("/bbs/topic")
@Validated
public class TopicController {

    @Resource
    private TopicService topicService;

    @PostMapping("/create")
    @Operation(summary = "创建论坛话题")
    @PreAuthorize("@ss.hasPermission('bbs:topic:create')")
    public CommonResult<Long> createTopic(@Valid @RequestBody TopicSaveReqVO createReqVO) {
        return success(topicService.createTopic(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新论坛话题")
    @PreAuthorize("@ss.hasPermission('bbs:topic:update')")
    public CommonResult<Boolean> updateTopic(@Valid @RequestBody TopicSaveReqVO updateReqVO) {
        topicService.updateTopic(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除论坛话题")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bbs:topic:delete')")
    public CommonResult<Boolean> deleteTopic(@RequestParam("id") Long id) {
        topicService.deleteTopic(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得论坛话题")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bbs:topic:query')")
    public CommonResult<TopicRespVO> getTopic(@RequestParam("id") Long id) {
        TopicDO topic = topicService.getTopic(id);
        return success(BeanUtils.toBean(topic, TopicRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得论坛话题分页")
    @PreAuthorize("@ss.hasPermission('bbs:topic:query')")
    public CommonResult<PageResult<TopicRespVO>> getTopicPage(@Valid TopicPageReqVO pageReqVO) {
        PageResult<TopicDO> pageResult = topicService.getTopicPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TopicRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出论坛话题 Excel")
    @PreAuthorize("@ss.hasPermission('bbs:topic:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTopicExcel(@Valid TopicPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TopicDO> list = topicService.getTopicPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "论坛话题.xls", "数据", TopicRespVO.class,
                        BeanUtils.toBean(list, TopicRespVO.class));
    }

}