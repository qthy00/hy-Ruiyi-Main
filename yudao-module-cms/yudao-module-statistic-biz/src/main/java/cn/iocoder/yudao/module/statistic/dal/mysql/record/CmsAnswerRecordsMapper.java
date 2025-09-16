package cn.iocoder.yudao.module.statistic.dal.mysql.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.CmsAnswerRecordsPageReqVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户答题记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsAnswerRecordsMapper extends BaseMapperX<CmsAnswerRecordsDO> {

    default PageResult<CmsAnswerRecordsDO> selectPage(CmsAnswerRecordsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsAnswerRecordsDO>()
                .eqIfPresent(CmsAnswerRecordsDO::getUserId, reqVO.getUserId())
                .eqIfPresent(CmsAnswerRecordsDO::getQuestionId, reqVO.getQuestionId())
                .eqIfPresent(CmsAnswerRecordsDO::getAnswer, reqVO.getUserAnswer())
                .eqIfPresent(CmsAnswerRecordsDO::getCorrect, reqVO.getCorrect())
                .eqIfPresent(CmsAnswerRecordsDO::getScore, reqVO.getScore())
                .betweenIfPresent(CmsAnswerRecordsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsAnswerRecordsDO::getId));
    }

    default List<CmsAnswerRecordsDO> selectByUid(Long uid){
        return selectList(new LambdaQueryWrapperX<CmsAnswerRecordsDO>()
                .eq(CmsAnswerRecordsDO::getUserId, uid));
    }
}