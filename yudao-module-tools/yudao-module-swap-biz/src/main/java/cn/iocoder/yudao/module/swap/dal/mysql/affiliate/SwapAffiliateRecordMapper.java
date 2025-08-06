package cn.iocoder.yudao.module.swap.dal.mysql.affiliate;

import cn.hutool.core.bean.BeanUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateRecordDO;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.toolkit.MPJWrappers;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 佣金记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapAffiliateRecordMapper extends BaseMapperX<SwapAffiliateRecordDO> {

    default PageResult<SwapAffiliateRecordDO> selectPage(SwapAffiliateRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapAffiliateRecordDO>()
                .eqIfPresent(SwapAffiliateRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapAffiliateRecordDO::getBizType, reqVO.getBizType())
                .eqIfPresent(SwapAffiliateRecordDO::getStatus, reqVO.getStatus())
                .eqIfPresent(SwapAffiliateRecordDO::getSourceUserLevel, reqVO.getSourceUserLevel())
                .betweenIfPresent(SwapAffiliateRecordDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SwapAffiliateRecordDO::getSiteId, reqVO.getSiteId())
                .orderByDesc(SwapAffiliateRecordDO::getId));
    }

    default List<UserAffiliateSummaryRespBO> selectCountAndSumPriceByUserIdInAndBizTypeAndStatus(Set<Long> userIds, Integer bizType, Integer status){
        List<Map<String, Object>> list = selectMaps(MPJWrappers.lambdaJoin(SwapAffiliateRecordDO.class)
                .select(SwapAffiliateRecordDO::getUserId)
                .selectCount(SwapAffiliateRecordDO::getId, UserAffiliateSummaryRespBO::getCount)
                .selectSum(SwapAffiliateRecordDO::getPrice)
                .in(SwapAffiliateRecordDO::getUserId, userIds)
                .eq(SwapAffiliateRecordDO::getBizType, bizType)
                .eq(SwapAffiliateRecordDO::getStatus, status)
                .groupBy(SwapAffiliateRecordDO::getUserId)); // 按照 userId 聚合
        return BeanUtil.copyToList(list, UserAffiliateSummaryRespBO.class);
    }

    @Select("SELECT SUM(price) FROM swap_affiliate_record " +
            "WHERE user_id = #{userId} AND site_id = #{siteId} AND biz_type = #{bizType} AND status = #{status} " +
            "AND unfreeze_time BETWEEN #{beginTime} AND #{endTime} AND deleted = FALSE")
    Integer selectSummaryPriceByUserIdAndBizTypeAndCreateTimeBetween(@Param("userId") Long userId,
                                                                     @Param("siteId") Long siteId,
                                                                     @Param("bizType") Integer bizType,
                                                                     @Param("status") Integer status,
                                                                     @Param("beginTime") LocalDateTime beginTime,
                                                                     @Param("endTime") LocalDateTime endTime);

    default List<SwapAffiliateRecordDO> selectListByBizTypeAndBizId(Integer bizType, String bizId) {
        return selectList(SwapAffiliateRecordDO::getBizType, bizType,
                SwapAffiliateRecordDO::getBizId, bizId);
    }

    default int updateByIdAndStatus(Integer id, Integer status, SwapAffiliateRecordDO updateObj) {
        return update(updateObj, new LambdaQueryWrapper<SwapAffiliateRecordDO>()
                .eq(SwapAffiliateRecordDO::getId, id)
                .eq(SwapAffiliateRecordDO::getStatus, status));
    }
}