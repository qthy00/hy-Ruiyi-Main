package cn.iocoder.yudao.module.member.service.stat;

/**
 * @author Lilia
 * @Description 会员统计数据记录
 * @date 2025/3/4 18:04
 **/
public interface IMemberStatData {
    String BEAN_PREFIX = "MemberDataStat_";

    String getType();

    /**
     * 数据存储字段名
     *
     * @see cn.iocoder.yudao.module.member.dal.dataobject.stat.MemberStatDataDO
     * @return
     */
    String getField();
}
