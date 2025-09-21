package cn.iocoder.yudao.module.member.dal.mysql.qBank.paper;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.controller.admin.qBank.paper.vo.MemberPaperPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.paper.MemberPaperDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 存储用户的交卷情况 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberPaperMapper extends BaseMapperX<MemberPaperDO> {

    default PageResult<MemberPaperDO> selectPage(MemberPaperPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberPaperDO>()
                .eqIfPresent(MemberPaperDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberPaperDO::getPaperId, reqVO.getPaperId())
                .betweenIfPresent(MemberPaperDO::getStartTime, reqVO.getStartTime())
                .betweenIfPresent(MemberPaperDO::getSubmitTime, reqVO.getSubmitTime())
                .eqIfPresent(MemberPaperDO::getScore, reqVO.getScore())
                .eqIfPresent(MemberPaperDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(MemberPaperDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberPaperDO::getId));
    }

}