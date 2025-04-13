package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkMapper;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 图集内容资源引用统计
 * @date 2025/4/12 05:56 
 **/
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + FriendLinkResourceStat.TYPE)
public class FriendLinkResourceStat implements CmsResourceStat {

    public static final String TYPE = "FriendLink";

    private final CmsLinkMapper linkMapper;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastId = 0L;
        int count = 0;
        long total = linkMapper.selectCount(CmsLinkDO::getSiteId, siteId);
               
        while (true) {
            LambdaQueryWrapper<CmsLinkDO> q = new LambdaQueryWrapper<CmsLinkDO>()
                    .select(List.of(CmsLinkDO::getLogo))
                    .eq(CmsLinkDO::getSiteId, siteId)
                    .gt(CmsLinkDO::getId, lastId)
                    .orderByAsc(CmsLinkDO::getId);
            Page<CmsLinkDO> page = linkMapper.selectPage(new Page<>(0, pageSize, false), q);
            for (CmsLinkDO friendLink : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计友情链接资源引用：" + count + " / " + total + "]");
                lastId = friendLink.getId();
                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(friendLink.getLogo());
                if (Objects.nonNull(internalURL)) {
                    quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                }
                AsyncTaskManager.checkInterrupt();
                count++;
            }
            if (page.getRecords().size() < pageSize) {
                break;
            }
        }
    }
}
