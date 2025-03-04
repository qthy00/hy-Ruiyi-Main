package cn.iocoder.yudao.module.member.service.stat.impl;

import cn.iocoder.yudao.module.member.service.stat.IMemberStatData;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 关注数
 * @date 2025/3/4 18:06
 **/
@Component(IMemberStatData.BEAN_PREFIX + FollowMemberStatData.TYPE)
public class FollowMemberStatData implements IMemberStatData {

    public static final String TYPE = "follow";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getField() {
        return "intValue2";
    }
}
