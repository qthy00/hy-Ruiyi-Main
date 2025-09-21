package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.tools.ToolsVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.redis.UsageCountMonitoredDAO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import cn.iocoder.yudao.module.search.api.SearchLogApi;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 23:42
 **/
@Tag(name = "用户 APP - 在线工具库API接口")
@RestController
@RequestMapping("/cms/qBank")
@Validated
@RequiredArgsConstructor
public class AppCmsQBankController {

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsToolsService toolsService;

    private final CmsTagWordService tagService;

    private final UsageCountMonitoredDAO usageCountMonitoredDAO;

    private final SearchLogApi searchLogApi;


    @GetMapping("/get")
    @PermitAll
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsToolsRespVO> getTools(@RequestParam("id") Long id) {
        CmsContentDO content = this.contentService.dao().getById(id);
        if (content == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", id);
        }
        CmsToolsDO extendEntity = this.toolsService.dao().getById(id);
        ToolsVO vo = ToolsVO.newInstance(content, extendEntity);
        CmsToolsRespVO respVO = BeanUtils.toBean(vo, CmsToolsRespVO.class);
        respVO.setUpdateTime(content.getUpdateTime());
        respVO.setRelationCategoryId(extendEntity.getRelationCategory());
        Long usage = usageCountMonitoredDAO.getMonthlyUsage(id);
        respVO.setMonthlyUsage(usage);

        return success(respVO);
    }

}
