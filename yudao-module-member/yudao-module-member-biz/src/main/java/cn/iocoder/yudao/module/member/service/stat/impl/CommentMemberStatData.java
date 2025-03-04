package cn.iocoder.yudao.module.member.service.stat.impl;

import cn.iocoder.yudao.module.member.service.stat.IMemberStatData;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 会员评论数统计
 * @date 2025/3/4 18:05
 **/
@Component(IMemberStatData.BEAN_PREFIX + CommentMemberStatData.TYPE)
public class CommentMemberStatData implements IMemberStatData {

    public static final String TYPE = "comment";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getField() {
        return "intValue3";
    }
}
