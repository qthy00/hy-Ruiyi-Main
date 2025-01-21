package cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked.CmsExamQuestionUncheckedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    @PutMapping("/update")
    @Operation(summary = "更新试题-待确认答案表（采集数据）")
    public CommonResult<Boolean> updateExamQuestionUnchecked(@Valid @RequestBody CmsExamQuestionUncheckedSaveReqVO updateReqVO) throws IllegalAccessException {
        examQuestionUncheckedService.updateExamQuestionUnchecked(updateReqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得试题-待确认答案表（采集数据）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsExamQuestionUncheckedRespVO> getExamQuestionUnchecked(@RequestParam("id") Long id) {
        return success(examQuestionUncheckedService.getExamQuestionUnchecked(id));
    }

    @GetMapping("/one-more")
    @Operation(summary = "获得试题-待确认答案表（采集数据）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @Parameter(name = "type", description = "操作方向", required = true, example = "next")
    public CommonResult<CmsExamQuestionUncheckedRespVO> getExamQuestionUncheckedOneMore(@RequestParam("id") Long id,
                                                                                        @RequestParam("type") String type) {
        return success(examQuestionUncheckedService.getExamQuestionUncheckedOneMore(id, type));
    }

    @GetMapping("/page")
    @Operation(summary = "获得试题-待确认答案表（采集数据）分页")
    public CommonResult<PageResult<CmsExamQuestionUncheckedRespVO>> getExamQuestionUncheckedPage(@Valid CmsExamQuestionUncheckedPageReqVO pageReqVO) {
        PageResult<CmsExamQuestionUncheckedDO> pageResult = examQuestionUncheckedService.getExamQuestionUncheckedPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsExamQuestionUncheckedRespVO.class));
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除网站友链配置")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteContent(@RequestParam("id") Long id) {
        examQuestionUncheckedService.deleteContent(id);
        return success(true);
    }

}