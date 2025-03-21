package cn.iocoder.yudao.module.statistic.dal.mysql.siteVisitLog;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.siteVisitLog.CmsSiteVisitLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站点浏览日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSiteVisitLogMapper extends BaseMapperX<CmsSiteVisitLogDO> {
}