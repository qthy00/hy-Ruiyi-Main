package cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 试题-待确认答案表（采集数据） Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsExamQuestionUncheckedMapper extends BaseMapperX<CmsExamQuestionUncheckedDO> {

    default PageResult<CmsExamQuestionUncheckedDO> selectPage(CmsExamQuestionUncheckedPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                .eqIfPresent(CmsExamQuestionUncheckedDO::getCatalog, reqVO.getCatalog())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getCategory, reqVO.getCategory())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getOrigin, reqVO.getOrigin())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getType, reqVO.getType())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getPubTime, reqVO.getPubTime())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAcqTime, reqVO.getAcqTime())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getSource, reqVO.getSource())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getContent, reqVO.getContent())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getOptionBox, reqVO.getOptionBox())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswerAcq, reqVO.getAnswerAcq())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswerPic, reqVO.getAnswerPic())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getKeyword, reqVO.getKeyword())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAcqAddress, reqVO.getAcqAddress())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getIsChecked, reqVO.getIsChecked())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswer, reqVO.getAnswer())
                .orderByDesc(CmsExamQuestionUncheckedDO::getId));
    }

}