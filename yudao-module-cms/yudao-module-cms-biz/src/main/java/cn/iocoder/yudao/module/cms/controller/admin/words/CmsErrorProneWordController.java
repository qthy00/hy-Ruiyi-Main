package cn.iocoder.yudao.module.cms.controller.admin.words;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsErrorProneWordDO;
import cn.iocoder.yudao.module.cms.service.words.CmsErrorProneWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 易错词")
@RestController
@RequestMapping("/cms/error-prone-word")
@Validated
public class CmsErrorProneWordController {

    @Resource
    private CmsErrorProneWordService errorProneWordService;

    @PostMapping("/create")
    @Operation(summary = "创建易错词")
    @PreAuthorize("@ss.hasPermission('cms:error-prone-word:create')")
    public CommonResult<Long> createErrorProneWord(@Valid @RequestBody CmsErrorProneWordSaveReqVO createReqVO) {
        return success(errorProneWordService.createErrorProneWord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新易错词")
    @PreAuthorize("@ss.hasPermission('cms:error-prone-word:update')")
    public CommonResult<Boolean> updateErrorProneWord(@Valid @RequestBody CmsErrorProneWordSaveReqVO updateReqVO) {
        errorProneWordService.updateErrorProneWord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除易错词")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:error-prone-word:delete')")
    public CommonResult<Boolean> deleteErrorProneWord(@RequestParam("ids") List<Long> ids) {
        errorProneWordService.deleteErrorProneWord(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得易错词")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:error-prone-word:query')")
    public CommonResult<CmsErrorProneWordRespVO> getErrorProneWord(@RequestParam("id") Long id) {
        CmsErrorProneWordDO errorProneWord = errorProneWordService.getErrorProneWord(id);
        return success(BeanUtils.toBean(errorProneWord, CmsErrorProneWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得易错词分页")
    @PreAuthorize("@ss.hasPermission('cms:error-prone-word:query')")
    public CommonResult<PageResult<CmsErrorProneWordRespVO>> getErrorProneWordPage(@Valid CmsErrorProneWordPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            pageReqVO.setOwner(siteId.toString());
        }
        PageResult<CmsErrorProneWordDO> pageResult = errorProneWordService.getErrorProneWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsErrorProneWordRespVO.class));
    }

    @PostMapping("/check")
    @Operation(summary = "查找指定内容中的易错词")
    @PreAuthorize("@ss.hasPermission('cms:error-prone-word:query')")
    public CommonResult<List<Map<String, String>>> exportSensitiveWordExcel(@RequestBody String text) {
        Map<String, String> words = errorProneWordService.check(text);
        List<Map<String, String>> list = words.entrySet().stream()
                .map(e -> Map.of("w", e.getKey(), "r", e.getValue())).toList();
        return success(list);
    }

}