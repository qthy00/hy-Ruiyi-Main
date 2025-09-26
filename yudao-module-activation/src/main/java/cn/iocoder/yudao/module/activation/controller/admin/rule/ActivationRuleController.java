package cn.iocoder.yudao.module.activation.controller.admin.rule;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.activation.controller.admin.rule.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import cn.iocoder.yudao.module.activation.service.rule.ActivationRuleService;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 激活码规则配置")
@RestController
@RequestMapping("/activation/rule")
@Validated
public class ActivationRuleController {

    @Resource
    private ActivationRuleService ruleService;

    @Resource
    private CmsToolsService toolsService;

    @PostMapping("/create")
    @Operation(summary = "创建激活码规则配置")
    @PreAuthorize("@ss.hasPermission('activation:rule:create')")
    public CommonResult<Long> createRule(@Valid @RequestBody ActivationRuleSaveReqVO createReqVO) {
        return success(ruleService.createRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新激活码规则配置")
    @PreAuthorize("@ss.hasPermission('activation:rule:update')")
    public CommonResult<Boolean> updateRule(@Valid @RequestBody ActivationRuleSaveReqVO updateReqVO) {
        ruleService.updateRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除激活码规则配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('activation:rule:delete')")
    public CommonResult<Boolean> deleteRule(@RequestParam("id") Long id) {
        ruleService.deleteRule(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除激活码规则配置")
    @PreAuthorize("@ss.hasPermission('activation:rule:delete')")
    public CommonResult<Boolean> deleteRuleList(@RequestParam("ids") List<Long> ids) {
        ruleService.deleteRuleListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得激活码规则配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('activation:rule:query')")
    public CommonResult<ActivationRuleRespVO> getRule(@RequestParam("id") Long id) {
        ActivationRuleDO rule = ruleService.getRule(id);
        if (rule == null) {
            return success(null);
        }
        LocalDateTime[] validTime = {rule.getValidFrom(), rule.getValidTo()};
        ActivationRuleRespVO respVO = BeanUtils.toBean(rule, ActivationRuleRespVO.class);
        respVO.setValidTime(validTime);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得激活码规则配置分页")
    @PreAuthorize("@ss.hasPermission('activation:rule:query')")
    public CommonResult<PageResult<ActivationRuleListRespVO>> getRulePage(@Valid ActivationRulePageReqVO reqVO) {
        PageResult<ActivationRuleDO> pageResult = ruleService.getRulePage(reqVO);
        if (pageResult.getList().isEmpty()) {
            return success(new PageResult<>(pageResult.getTotal()));
        }
        List<ActivationRuleListRespVO> result = new ArrayList<>();
        for (ActivationRuleDO rule : pageResult.getList()) {
            LocalDateTime[] validTime = {rule.getValidFrom(), rule.getValidTo()};

            ActivationRuleListRespVO respVO = BeanUtils.toBean(rule, ActivationRuleListRespVO.class);
            respVO.setValidTime(validTime);

            switch (rule.getPurpose()) {
                case "tools":
                    List<CmsToolsDO> list = toolsService.getToolsSimpleList();
                    Map<Long, String> dataNameMap = list.stream()
                            .collect(Collectors.toMap(
                                    CmsToolsDO::getContentId,
                                    CmsToolsDO::getName,
                                    (existing, replacement) -> replacement, // 重复键时保留新值
                                    HashMap::new // 显式使用HashMap，允许值为null
                            ));

                    List<String> dataNames = Objects.requireNonNullElse(rule.getDataIds(), Collections.emptyList())
                            .stream()
                            .map(dataNameMap::get) // 直接映射id到名称
                            .collect(Collectors.toList());

                    respVO.setPurpose("工具");
                    respVO.setDataNames(dataNames);
                    break;
                case "download":
                    respVO.setPurpose("会员");
                    break;
                case "coupon":
                    respVO.setPurpose("代金券");
                    break;
                case "point":
                    respVO.setPurpose("积分");
                    break;
                default:
                    respVO.setPurpose("其他");
                    break;
            }
            respVO.setValidTime(validTime);
            result.add(respVO);
        }
        return success(new PageResult<>(result, pageResult.getTotal()));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得激活码规则配置精简列表")
    @PreAuthorize("@ss.hasPermission('activation:rule:query')")
    public CommonResult<List<ActivationRuleSimpleRespVO>> getRuleSimpleList() {
        List<ActivationRuleDO> list = ruleService.getRuleList();
        return success(BeanUtils.toBean(list, ActivationRuleSimpleRespVO.class));
    }



    @GetMapping("/export-excel")
    @Operation(summary = "导出激活码规则配置 Excel")
    @PreAuthorize("@ss.hasPermission('activation:rule:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRuleExcel(@Valid ActivationRulePageReqVO pageReqVO,
                                HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ActivationRuleDO> list = ruleService.getRulePage(pageReqVO).getList();
        // 导出 Excel
        List<ActivationRuleListRespVO> result = new ArrayList<>();
        for (ActivationRuleDO rule : list) {
            LocalDateTime[] validTime = {rule.getValidFrom(), rule.getValidTo()};

            ActivationRuleListRespVO respVO = BeanUtils.toBean(rule, ActivationRuleListRespVO.class);
            respVO.setValidTime(validTime);

            switch (rule.getPurpose()) {
                case "tools":
                    List<CmsToolsDO> tools = toolsService.getToolsSimpleList();
                    Map<Long, String> dataNameMap = tools.stream()
                            .collect(Collectors.toMap(
                                    CmsToolsDO::getContentId,
                                    CmsToolsDO::getName,
                                    (existing, replacement) -> replacement, // 重复键时保留新值
                                    HashMap::new // 显式使用HashMap，允许值为null
                            ));

                    List<String> dataNames = Objects.requireNonNullElse(rule.getDataIds(), Collections.emptyList())
                            .stream()
                            .map(dataNameMap::get) // 直接映射id到名称
                            .collect(Collectors.toList());

                    respVO.setPurpose("工具");
                    respVO.setDataNames(dataNames);
                    break;
                case "download":
                    respVO.setPurpose("会员");
                    break;
                case "coupon":
                    respVO.setPurpose("代金券");
                    break;
                case "point":
                    respVO.setPurpose("积分");
                    break;
                default:
                    respVO.setPurpose("其他");
                    break;
            }
            respVO.setValidTime(validTime);
            result.add(respVO);
        }

        ExcelUtils.write(response, "激活码规则配置.xls", "数据", ActivationRuleListRespVO.class,
                result);
    }

}