package cn.iocoder.yudao.module.cms.member.service;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import cn.iocoder.yudao.module.member.service.stat.impl.ContributeMemberStatData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 17:49
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class MemberEventService {

    private final MemberStatDataService memberStatDataService;

    public void afterContentSaveEvent(ContentSendMessage message) {
        Long contributorId = message.getContent().getContentEntity().getContributorId();
        if (message.getAdd() && IdUtils.validate(contributorId)) {
            // 更新会员文章数量
            memberStatDataService.changeMemberStatData(contributorId, ContributeMemberStatData.TYPE, 1);
        }
    }

    public void afterContentDeleteEvent(ContentSendMessage message) {
        Long contributorId = message.getContent().getContentEntity().getContributorId();
        if (IdUtils.validate(contributorId)) {
            // 更新会员文章数量
            memberStatDataService.changeMemberStatData(contributorId, ContributeMemberStatData.TYPE, -1);
        }
    }
}
