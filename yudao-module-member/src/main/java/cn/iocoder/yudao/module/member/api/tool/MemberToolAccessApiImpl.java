package cn.iocoder.yudao.module.member.api.tool;

import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/18 13:51
 **/
@Service
public class MemberToolAccessApiImpl implements MemberToolAccessApi{

    @Resource
    private MemberToolAccessService toolAccessService;


    @Override
    public void updateToolAccess(Long toolId, Long userId, Long siteId, Integer quantity) {
         toolAccessService.updateToolAccessByPaid(toolId, userId, siteId, quantity);
    }
}
