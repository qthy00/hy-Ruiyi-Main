package cn.iocoder.yudao.module.member.service.stat.impl;

import cn.iocoder.yudao.module.member.service.stat.IMemberStatData;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 会员投稿数统计
 * @date 2025/3/4 18:05
 **/
@Component(IMemberStatData.BEAN_PREFIX + ContributeMemberStatData.TYPE)
public class ContributeMemberStatData implements IMemberStatData {

    public static final String TYPE = "contribute";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getField() {
        return "intValue4";
    }
}

