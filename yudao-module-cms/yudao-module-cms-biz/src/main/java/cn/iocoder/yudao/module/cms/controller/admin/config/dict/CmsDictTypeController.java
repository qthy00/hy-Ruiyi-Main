package cn.iocoder.yudao.module.cms.controller.admin.config.dict;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypeSimpleDTO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypeDTO;
import cn.iocoder.yudao.module.system.service.dict.DictTypeService;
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

@Tag(name = "管理后台 - 字典类型")
@RestController
@RequestMapping("/cms/dict-type")
@Validated
public class CmsDictTypeController {


    @Resource
    private DictTypeService dictTypeService;

    @PostMapping("/create")
    @Operation(summary = "创建字典类型")
    @PreAuthorize("@ss.hasPermission('cms:dict:create')")
    public CommonResult<Long> createDictType(@Valid @RequestBody DictTypeDTO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        createReqVO.setModule(DictModuleEnum.CMS.getStatus());
        Long dictTypeId = dictTypeService.createDictType(createReqVO);
        return success(dictTypeId);
    }

    @PutMapping("/update")
    @Operation(summary = "修改字典类型")
    @PreAuthorize("@ss.hasPermission('cms:dict:update')")
    public CommonResult<Boolean> updateDictType(@Valid @RequestBody DictTypeDTO updateReqVO) {
        updateReqVO.setModule(DictModuleEnum.CMS.getStatus());
        dictTypeService.updateDictType(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除字典类型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:dict:delete')")
    public CommonResult<Boolean> deleteDictType(Long id) {
        dictTypeService.deleteDictType(id);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得字典类型的分页列表")
    @PreAuthorize("@ss.hasPermission('cms:dict:query')")
    public CommonResult<PageResult<DictTypeDTO>> pageDictTypes(@Valid DictTypePageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            pageReqVO.setSiteId(List.of(siteId, 0L));
        }
        pageReqVO.setModule(DictModuleEnum.CMS.getStatus());
        PageResult<DictTypeDO> page = dictTypeService.getDictTypePage(pageReqVO);
        return success(BeanUtils.toBean(page, DictTypeDTO.class));
    }

    @Operation(summary = "/查询字典类型详细")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @GetMapping(value = "/get")
    @PreAuthorize("@ss.hasPermission('cms:dict:query')")
    public CommonResult<DictTypeDTO> getDictType(@RequestParam("id") Long id) {
        DictTypeDO dictType = dictTypeService.getDictType(id);
        return success(BeanUtils.toBean(dictType, DictTypeDTO.class));
    }

    @GetMapping(value = {"/list-cms-simple"})
    @Operation(summary = "获得CMS模块字典类型列表", description = "包括开启 + 禁用的字典类型，主要用于前端的下拉选项")
    // 无需添加权限认证，因为前端全局都需要
    public CommonResult<List<DictTypeSimpleDTO>> getSimpleDictTypeList() {
        Long siteId = ServletUtils.getCurrentSite();
        List<DictTypeDO> list = dictTypeService.getDictTypeListByModule(DictModuleEnum.CMS.getStatus(), siteId);
        return success(BeanUtils.toBean(list, DictTypeSimpleDTO.class));
    }

}
