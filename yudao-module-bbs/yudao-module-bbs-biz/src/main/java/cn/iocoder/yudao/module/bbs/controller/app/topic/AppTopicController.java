package cn.iocoder.yudao.module.bbs.controller.app.topic;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.TopicRespVO;
import cn.iocoder.yudao.module.bbs.controller.app.topic.vo.AppTopicRespVO;
import cn.iocoder.yudao.module.bbs.controller.app.topic.vo.AppTopicSimpleRespVO;
import cn.iocoder.yudao.module.bbs.convert.topic.ForumTopicConvert;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.module.bbs.service.topic.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-11 22:18
 **/
@Tag(name = "用户 APP - 论坛话题")
@RestController
@RequestMapping("/bbs/topic")
@Validated
public class AppTopicController {

    @Resource
    private TopicService topicService;

    @GetMapping("/get")
    @Operation(summary = "获得论坛话题")
    @Parameter(name = "topic", description = "话题", required = true, example = "考试资讯")
    public CommonResult<AppTopicRespVO> getTopic(@RequestParam("topic") String topic) {
        TopicDO topicDO = topicService.getTopicByName(topic);
        return success(BeanUtils.toBean(topicDO, AppTopicRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得论坛话题列表")
    @Parameter(name = "keyword", description = "话题", required = false,  example = "考试资讯")
    public CommonResult<List<AppTopicSimpleRespVO>> getTopicList(@RequestParam(value = "keyword", required = false) String keyword) {
        List<TopicDO> topics = topicService.getTopicListTop(keyword);
        return success(ForumTopicConvert.INSTANCE.convertList(topics));
    }

}
