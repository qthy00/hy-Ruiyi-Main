package cn.iocoder.yudao.module.statistic.dal.mysql.ad;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdClickLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.statistic.controller.admin.ad.vo.*;

/**
 * 广告点击日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface AdClickLogMapper extends BaseMapperX<AdClickLogDO> {

}