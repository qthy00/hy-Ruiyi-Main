package cn.iocoder.yudao.module.member.controller.admin.question;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

import cn.iocoder.yudao.module.member.controller.admin.question.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import cn.iocoder.yudao.module.member.service.question.FaqQuestionService;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "管理后台 - 用户问题反馈")
@RestController
@RequestMapping("/member/faq-question")
@Validated
public class FaqQuestionController {

    @Resource
    private FaqQuestionService faqQuestionService;

    @Resource
    private MemberUserService userService;


    @PutMapping("/update")
    @Operation(summary = "更新用户问题反馈")
    @PreAuthorize("@ss.hasPermission('member:faq-question:update')")
    public CommonResult<Boolean> updateFaqQuestion(@Valid @RequestBody FaqQuestionUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();

        updateReqVO.setRepliedBy(userId.toString());
        faqQuestionService.updateFaqQuestion(updateReqVO);
        return success(true);
    }



    @PutMapping("/update-public")
    @Operation(summary = "更新用户问题反馈")
    @PreAuthorize("@ss.hasPermission('member:faq-question:update')")
    public CommonResult<Boolean> updateFaqQuestionPublicStatus(@Valid @RequestBody FaqQuestionUpdatePublicReqVO updateReqVO) {

        faqQuestionService.updateFaqQuestionPublicStatus(updateReqVO);
        return success(true);
    }



    @GetMapping("/get")
    @Operation(summary = "获得用户问题反馈")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:faq-question:query')")
    public CommonResult<FaqQuestionRespVO> getFaqQuestion(@RequestParam("id") Long id) {
        FaqQuestionDO faqQuestion = faqQuestionService.getFaqQuestion(id);
        if (faqQuestion == null) {
            return success(null);
        }
        FaqQuestionRespVO respVO = BeanUtils.toBean(faqQuestion, FaqQuestionRespVO.class);
        if(IdUtils.validate(faqQuestion.getUserId())){
            MemberUserDO user = userService.getUser(faqQuestion.getUserId());
            respVO.setUserName(StringUtils.isNotEmpty(user.getNickname()) ? user.getNickname() : user.getUserName());
            respVO.setContact(StrUtils.isNotEmpty(user.getMobile()) ? user.getMobile() : user.getEmail());
        }
        return success(respVO);
    }




    @GetMapping("/page")
    @Operation(summary = "获得用户问题反馈分页")
    @PreAuthorize("@ss.hasPermission('member:faq-question:query')")
    public CommonResult<PageResult<FaqQuestionRespVO>> getFaqQuestionPage(@Valid FaqQuestionPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<FaqQuestionDO> pageResult = faqQuestionService.getFaqQuestionPage(pageReqVO);

        List<FaqQuestionDO> list = pageResult.getList();
        if(list.isEmpty()){
            return success(new PageResult<>(List.of(), 0L));
        }

        Set<Long> userIds = list
                .stream()
                .map(FaqQuestionDO::getUserId)
                .collect(Collectors.toSet());

        List<MemberUserDO> userList = userService.getUserList(userIds);
        Map<Long, MemberUserDO> userMap = userList.stream()
                .collect(Collectors.toMap(MemberUserDO::getId, user -> user));

        List<FaqQuestionRespVO> voList = BeanUtils.toBean(list, FaqQuestionRespVO.class);

        voList.forEach(vo -> {
            MemberUserDO user = userMap.get(vo.getUserId());
            vo.setUserName(StringUtils.isNotEmpty(user.getNickname()) ? user.getNickname() : user.getUserName());
        });
        return success(new PageResult<>(voList, pageResult.getTotal()));
    }


}