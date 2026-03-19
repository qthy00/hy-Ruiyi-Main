package cn.iocoder.yudao.module.member.service.stat.impl;

import cn.iocoder.yudao.module.member.service.stat.IMemberStatData;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 粉丝数
 * @date 2025/3/4 18:06
 **/
@Component(IMemberStatData.BEAN_PREFIX + FollowerMemberStatData.TYPE)
public class FollowerMemberStatData implements IMemberStatData {

    public static final String TYPE = "follower";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getField() {
        return "intValue1";
    }
}

