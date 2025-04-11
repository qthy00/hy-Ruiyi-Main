package cn.iocoder.yudao.module.cms.controller.admin.config.dict;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.api.dict.dto.CmsDictTypePageDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.CmsDictTypeDTO;
import cn.iocoder.yudao.module.cms.enums.CmsDictStatusEnum;
import cn.iocoder.yudao.module.system.api.dict.DictTypeApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 字典类型")
@RestController
@RequestMapping("/cms/dict-type")
@Validated
public class CmsDictTypeController {

    @Resource
    private DictTypeApi dictTypeApi;

    @PostMapping("/create")
    @Operation(summary = "创建字典类型")
    @PreAuthorize("@ss.hasPermission('cms:dict:create')")
    public CommonResult<Long> createDictType(@Valid @RequestBody CmsDictTypeDTO createReqVO) {
        createReqVO.setCms(CmsDictStatusEnum.YES.getStatus());
        Long dictTypeId = dictTypeApi.createDictType(createReqVO);
        return success(dictTypeId);
    }

    @PutMapping("/update")
    @Operation(summary = "修改字典类型")
    @PreAuthorize("@ss.hasPermission('cms:dict:update')")
    public CommonResult<Boolean> updateDictType(@Valid @RequestBody CmsDictTypeDTO updateReqVO) {
        updateReqVO.setCms(CmsDictStatusEnum.YES.getStatus());
        dictTypeApi.updateDictType(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除字典类型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:dict:delete')")
    public CommonResult<Boolean> deleteDictType(Long id) {
        dictTypeApi.deleteDictType(id);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "获得字典类型的分页列表")
    @PreAuthorize("@ss.hasPermission('cms:dict:query')")
    public CommonResult<PageResult<CmsDictTypeDTO>> pageDictTypes(@Valid CmsDictTypePageDTO pageReqVO) {
        pageReqVO.setCms(CmsDictStatusEnum.YES.getStatus());
        PageResult<CmsDictTypeDTO> pageResult = dictTypeApi.getDictTypePage(pageReqVO);
        return success(pageResult);
    }

    @Operation(summary = "/查询字典类型详细")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @GetMapping(value = "/get")
    @PreAuthorize("@ss.hasPermission('cms:dict:query')")
    public CommonResult<CmsDictTypeDTO> getDictType(@RequestParam("id") Long id) {
        return success(dictTypeApi.getDictType(id));
    }

    //@GetMapping(value = {"/list-all-simple", "simple-list"})
    //@Operation(summary = "获得全部字典类型列表", description = "包括开启 + 禁用的字典类型，主要用于前端的下拉选项")
    //// 无需添加权限认证，因为前端全局都需要
    //public CommonResult<List<DictTypeSimpleRespVO>> getSimpleDictTypeList() {
    //    List<DictTypeDO> list = dictTypeApi.getDictTypeList();
    //    return success(BeanUtils.toBean(list, DictTypeSimpleRespVO.class));
    //}



    //@GetMapping(value = {"/list-cms-simple"})
    //@Operation(summary = "获得全部字典类型列表", description = "用于CMS模块的下拉选项")
    //// 无需添加权限认证，因为前端全局都需要
    //public CommonResult<List<DictTypeSimpleRespVO>> getSimpleDictTypeListForCms() {
    //    List<DictTypeDO> list = dictTypeApi.getDictTypeListForCms();
    //    return success(BeanUtils.toBean(list, DictTypeSimpleRespVO.class));
    //}



}
