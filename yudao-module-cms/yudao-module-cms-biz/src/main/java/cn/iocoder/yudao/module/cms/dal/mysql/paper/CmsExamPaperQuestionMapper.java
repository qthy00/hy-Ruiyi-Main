package cn.iocoder.yudao.module.cms.dal.mysql.paper;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.CmsExamPaperQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.QuestionWithAnswerVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperQuestionDO;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 试卷题目关联 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsExamPaperQuestionMapper extends BaseMapperX<CmsExamPaperQuestionDO> {

    default PageResult<CmsExamPaperQuestionDO> selectPage(CmsExamPaperQuestionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamPaperQuestionDO>()
                .eqIfPresent(CmsExamPaperQuestionDO::getPaperId, reqVO.getPaperId())
                .eqIfPresent(CmsExamPaperQuestionDO::getQuestionId, reqVO.getQuestionId())
                .eqIfPresent(CmsExamPaperQuestionDO::getQuestionType, reqVO.getQuestionType())
                .eqIfPresent(CmsExamPaperQuestionDO::getScore, reqVO.getScore())
                .eqIfPresent(CmsExamPaperQuestionDO::getSort, reqVO.getSort())
                .betweenIfPresent(CmsExamPaperQuestionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsExamPaperQuestionDO::getId));
    }


    @Select("SELECT q.id, q.content_id, q.type, q.content, q.options, q.parent_id, q.parent_son_type, q.parent_son_order, " +
            "q.parent_question, epq.score, epq.sort, q.analysis, q.answer, q.point  " +
            "FROM cms_info_exam_paper_question epq " +
            "JOIN cms_models_question q ON epq.question_id = q.content_id " +
            "WHERE epq.paper_id = #{paperId} " +
            "ORDER BY epq.sort ASC, q.parent_son_order ASC;")
    @Results({
            @Result(column = "options", property = "options",
                    typeHandler = JacksonTypeHandler.class) // 为options字段指定处理器
    })
    List<QuestionWithAnswerVO> selectQuestionsByPaperId(@Param("paperId") Long paperId);




}