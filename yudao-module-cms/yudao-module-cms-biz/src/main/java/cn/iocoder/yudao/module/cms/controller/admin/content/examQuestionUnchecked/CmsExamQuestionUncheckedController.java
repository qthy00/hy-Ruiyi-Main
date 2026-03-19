package cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked.CmsExamQuestionUncheckedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/30 20:36
 **/
@Tag(name = "管理后台 - 试题-待确认答案表（采集数据）")
@RestController
@RequestMapping("/cms/unchecked-exam")
@Validated
public class CmsExamQuestionUncheckedController {

    @Resource
    private CmsExamQuestionUncheckedService examQuestionUncheckedService;


    @GetMapping("/get")
    @Operation(summary = "获得试题-待确认答案表（采集数据）")
    @PreAuthorize("@ss.hasPermission('cms:unchecked-exam:query')")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsExamQuestionUncheckedRespVO> getExamQuestionUnchecked(@RequestParam("id") Long id) {

        return success(examQuestionUncheckedService.getExamQuestionUnchecked(id));
    }

    @GetMapping("/one-more")
    @Operation(summary = "获得试题-待确认答案表（采集数据）")
    @PreAuthorize("@ss.hasPermission('cms:unchecked-exam:query')")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @Parameter(name = "type", description = "操作方向", required = true, example = "next")
    public CommonResult<CmsExamQuestionUncheckedRespVO> getExamQuestionUncheckedOneMore(@RequestParam("id") Long id,
                                                                                        @RequestParam("type") String type) {
        return success(examQuestionUncheckedService.getExamQuestionUncheckedOneMore(id, type));
    }

    @GetMapping("/page")
    @Operation(summary = "获得试题-待确认答案表（采集数据）分页")
    @PreAuthorize("@ss.hasPermission('cms:unchecked-exam:query')")
    public CommonResult<PageResult<CmsExamQuestionUncheckedRespVO>> getExamQuestionUncheckedPage(@Valid CmsExamQuestionUncheckedPageReqVO pageReqVO) {
        PageResult<CmsExamQuestionUncheckedDO> pageResult = examQuestionUncheckedService.getExamQuestionUncheckedPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsExamQuestionUncheckedRespVO.class));
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除待审核信息")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:unchecked-exam:delete')")
    public CommonResult<Boolean> deleteContent(@RequestParam("ids") @NotEmpty List<Long> ids) {
        examQuestionUncheckedService.deleteContent(ids);
        return success(true);
    }


}