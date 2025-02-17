package cn.iocoder.yudao.module.spider.controller.admin.publish;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishPageReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishRespVO;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishSaveReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishSimpleListRespVO;
import cn.iocoder.yudao.module.spider.dal.dataobject.publish.SpiderPublishDO;
import cn.iocoder.yudao.module.spider.service.publish.SpiderPublishService;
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
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static java.util.Collections.singleton;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-16 4:18
 **/
@Tag(name = "管理后台 - 发布规则")
@RestController
@RequestMapping("/spider/publish")
@Validated
public class SpiderPublishController {

    //@Resource
    //private SpiderPublishService publishService;
    //
    //@PostMapping("/create")
    //@Operation(summary = "创建发布规则")
    //@PreAuthorize("@ss.hasPermission('spider:publish:create')")
    //public CommonResult<Integer> createPublish(@Valid @RequestBody SpiderPublishSaveReqVO createReqVO) {
    //    return success(publishService.createPublish(createReqVO));
    //}
    //
    //@PutMapping("/update")
    //@Operation(summary = "更新发布规则")
    //@PreAuthorize("@ss.hasPermission('spider:publish:update')")
    //public CommonResult<Boolean> updatePublish(@Valid @RequestBody SpiderPublishSaveReqVO updateReqVO) {
    //    publishService.updatePublish(updateReqVO);
    //    return success(true);
    //}
    //
    //@PutMapping("/update-status")
    //@Operation(summary = "更新发布状态")
    //@Parameter(name = "id", description = "编号", required = true)
    //@Parameter(name = "status", description = "状态", required = true)
    //@PreAuthorize("@ss.hasPermission('spider:publish:update')")
    //public CommonResult<Boolean> updatePublishStatus(@RequestParam("id") Integer id, @RequestParam("status") Integer status) {
    //    publishService.updateStatus(id, status);
    //    return success(true);
    //}
    //
    //@DeleteMapping("/delete")
    //@Operation(summary = "删除发布规则")
    //@Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('spider:publish:delete')")
    //public CommonResult<Boolean> deletePublish(@RequestParam("id") Integer id) {
    //    publishService.deletePublish(id);
    //    return success(true);
    //}
    //
    //@GetMapping("/get")
    //@Operation(summary = "获得发布规则")
    //@Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('spider:publish:query')")
    //public CommonResult<SpiderPublishRespVO> getPublish(@RequestParam("id") Integer id) {
    //    SpiderPublishDO publish = publishService.getPublish(id);
    //    return success(BeanUtils.toBean(publish, SpiderPublishRespVO.class));
    //}
    //
    //@GetMapping("/page")
    //@Operation(summary = "获得发布规则分页")
    //@PreAuthorize("@ss.hasPermission('spider:publish:query')")
    //public CommonResult<PageResult<SpiderPublishRespVO>> getPublishPage(@Valid SpiderPublishPageReqVO pageReqVO) {
    //    PageResult<SpiderPublishDO> pageResult = publishService.getPublishPage(pageReqVO);
    //    return success(BeanUtils.toBean(pageResult, SpiderPublishRespVO.class));
    //}
    //
    //@GetMapping("/simple-list")
    //@Operation(summary = "获得发布规则精简列表")
    //public CommonResult<List<SpiderPublishSimpleListRespVO>> getPublishSimpleList() {
    //    List<SpiderPublishDO> list = publishService.getPublishListByStatus(CommonStatusEnum.ENABLE.getStatus());
    //    return success(BeanUtils.toBean(list, SpiderPublishSimpleListRespVO.class));
    //}
    //
    //@GetMapping("/export-excel")
    //@Operation(summary = "导出发布规则 Excel")
    //@PreAuthorize("@ss.hasPermission('spider:publish:export')")
    //@ApiAccessLog(operateType = EXPORT)
    //public void exportPublishExcel(@Valid SpiderPublishPageReqVO pageReqVO,
    //                               HttpServletResponse response) throws IOException {
    //    pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
    //    List<SpiderPublishDO> list = publishService.getPublishPage(pageReqVO).getList();
    //    // 导出 Excel
    //    ExcelUtils.write(response, "发布规则.xls", "数据", SpiderPublishRespVO.class,
    //            BeanUtils.toBean(list, SpiderPublishRespVO.class));
    //}

}