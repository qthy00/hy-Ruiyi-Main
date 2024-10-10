package cn.iocoder.yudao.module.spider.controller.admin.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestRespVO;
import cn.iocoder.yudao.module.spider.service.task.SpiderTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    @Resource
    private SpiderTaskService spiderTaskService;

    @PostMapping("/test")
    @Operation(summary = "测试采集规则")
    @PreAuthorize("@ss.hasPermission('spider:task-list:create')")
    public CommonResult<List<SpiderTaskTestRespVO>> getTaskTest(@Valid @RequestBody SpiderTaskTestReqVO reqVO) throws Exception {
        return success(spiderTaskService.getTaskTest(reqVO));
    }
}
