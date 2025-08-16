package cn.iocoder.yudao.module.cms.controller.admin.words;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagWordGroupPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagWordGroupRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagWordGroupSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagWordGroupSimpleRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 标签词组")
@RestController
@RequestMapping("/cms/tag-word-group")
@Validated
public class CmsTagWordGroupController {

    @Resource
    private CmsTagWordGroupService tagWordGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建标签词组")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:create')")
    public CommonResult<Long> createTagWordGroup(@Valid @RequestBody CmsTagWordGroupSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            createReqVO.setOwner(siteId.toString());
        }
        return success(tagWordGroupService.createTagWordGroup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签词组")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:update')")
    public CommonResult<Boolean> updateTagWordGroup(@Valid @RequestBody CmsTagWordGroupSaveReqVO updateReqVO) {
        tagWordGroupService.updateTagWordGroup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签词组")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:tag-word:delete')")
    public CommonResult<Boolean> deleteTagWordGroup(@RequestParam("ids") List<Long> ids) {
        tagWordGroupService.deleteTagWordGroup(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得标签词组")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    public CommonResult<CmsTagWordGroupRespVO> getTagWordGroup(@RequestParam("id") Long id) {
        CmsTagWordGroupDO tagWordGroup = tagWordGroupService.getTagWordGroup(id);
        return success(BeanUtils.toBean(tagWordGroup, CmsTagWordGroupRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得标签词组分页")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    public CommonResult<PageResult<CmsTagWordGroupRespVO>> getTagWordGroupPage(@Valid CmsTagWordGroupPageReqVO pageReqVO) {
        PageResult<CmsTagWordGroupDO> pageResult = tagWordGroupService.getTagWordGroupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsTagWordGroupRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得标签词组分页")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    public CommonResult<List<CmsTagWordGroupSimpleRespVO>> getTagWordGroupSimpleList() {
        Long siteId = ServletUtils.getCurrentSite();
        List<CmsTagWordGroupDO> pageResult = tagWordGroupService.getTagWordGroupList(siteId);
        return success(BeanUtils.toBean(pageResult, CmsTagWordGroupSimpleRespVO.class));
    }


}