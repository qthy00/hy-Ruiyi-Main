package cn.iocoder.yudao.module.member.api.expconfig;

import cn.iocoder.yudao.module.member.service.expconfig.ExpConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 11:15
 **/
@Service
@Validated
public class MemberExpConfigApiImpl implements MemberExpConfigApi{

    @Resource
    private ExpConfigService expConfigService;

    @Override
    public void triggerExpOperation(String expOpType, Long memberId) {
        expConfigService.triggerExpOperation(expOpType, memberId);
    }
}
