package cn.iocoder.yudao.module.member.dal.mysql.searchHistory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistoryPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.searchHistory.MemberSearchHistoryDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户搜索记录表 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberSearchHistoryMapper extends BaseMapperX<MemberSearchHistoryDO> {

    default PageResult<MemberSearchHistoryDO> selectPage(MemberSearchHistoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberSearchHistoryDO>()
                .eqIfPresent(MemberSearchHistoryDO::getUid, reqVO.getUid())
                .eqIfPresent(MemberSearchHistoryDO::getKeyword, reqVO.getKeyword())
                .eqIfPresent(MemberSearchHistoryDO::getVicword, reqVO.getVicword())
                .eqIfPresent(MemberSearchHistoryDO::getNum, reqVO.getNum())
                .eqIfPresent(MemberSearchHistoryDO::getResult, reqVO.getResult())
                .betweenIfPresent(MemberSearchHistoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberSearchHistoryDO::getId));
    }

}