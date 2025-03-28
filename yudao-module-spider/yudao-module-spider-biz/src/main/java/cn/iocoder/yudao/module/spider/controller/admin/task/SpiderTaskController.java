package cn.iocoder.yudao.module.spider.controller.admin.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.*;
import cn.iocoder.yudao.module.spider.service.task.SpiderTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 6:08
 **/
@Tag(name = "管理后台 - 爬虫任务实例")
@RestController
@RequestMapping("/spider/task")
@Validated
public class SpiderTaskController {

    //@Resource
    //private SpiderTaskService spiderTaskService;
    //
    //@PostMapping("/test")
    //@Operation(summary = "测试采集规则")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:test')")
    //public CommonResult<List<SpiderTaskTestRespVO>> getTaskTest(@Valid @RequestBody SpiderTaskTestReqVO reqVO) throws IOException, NoSuchAlgorithmException {
    //    return success(spiderTaskService.getTaskTest(reqVO));
    //}
    //
    //@PostMapping("/testList")
    //@Operation(summary = "测试通过列表页获取内容页")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:test')")
    //public CommonResult<List<SpiderTaskTestListRespVO>> getTaskTestList(@Valid @RequestBody UrlPropertiesVO reqVO) {
    //    return success(spiderTaskService.getTaskTestList(reqVO));
    //}
    //
    //@PostMapping("/collect/single")
    //@Operation(summary = "采集单个内容地址")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:collect')")
    //public CommonResult<List<SpiderTaskTestRespVO>> getSingleCollect(@Valid @RequestBody SpiderTaskSingleReqVO reqVO) throws IOException, NoSuchAlgorithmException {
    //    return success(spiderTaskService.getSingleCollect(reqVO.getTaskId(), reqVO.getTargetUrl()));
    //}
    //
    //@GetMapping("/collect/start")
    //@Operation(summary = "启动任务")
    //@Parameter(name = "taskId", description = "任务id")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:collect')")
    //public CommonResult<Boolean> startTask(@RequestParam("taskId") Integer taskId, @RequestParam("userId") Long userId) throws InterruptedException {
    //    spiderTaskService.startTask(taskId, userId);
    //    return success(true);
    //}
    //
    //@GetMapping("/collect/pause")
    //@Operation(summary = "暂停任务")
    //@Parameter(name = "taskId", description = "任务id")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:collect')")
    //public CommonResult<Boolean> pauseTask(@RequestParam("taskId") Integer taskId, @RequestParam("userId") Long userId) {
    //    spiderTaskService.pauseTask(taskId);
    //    return success(true);
    //}
    //
    //@GetMapping("/collect/resume")
    //@Operation(summary = "恢复任务")
    //@Parameter(name = "taskId", description = "任务id")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:collect')")
    //public CommonResult<Boolean> resumeTask(@RequestParam("taskId") Integer taskId, @RequestParam("userId") Long userId) {
    //    spiderTaskService.resumeTask(taskId, userId);
    //    return success(true);
    //}
    //
    //
    //@GetMapping("/collect/stop")
    //@Operation(summary = "停止任务")
    //@Parameter(name = "taskId", description = "任务id")
    //@PreAuthorize("@ss.hasPermission('spider:task-list:collect')")
    //public CommonResult<Boolean> stopTask(@RequestParam("taskId") Integer taskId) {
    //    spiderTaskService.stopTask(taskId);
    //    return success(true);
    //}
    //
    //
    //@DeleteMapping("/clear-data")
    //@Operation(summary = "根据任务Id删除记录")
    //@Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('spider:task-list:collect')")
    //public CommonResult<Boolean> clearCollectionData(@RequestParam("id") Integer taskId) {
    //    spiderTaskService.clearCollectionData(taskId);
    //    return success(true);
    //}


}
