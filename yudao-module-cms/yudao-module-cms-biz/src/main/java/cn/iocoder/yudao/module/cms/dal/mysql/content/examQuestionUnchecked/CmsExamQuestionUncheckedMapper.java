package cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 试题-待确认答案表（采集数据） Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsExamQuestionUncheckedMapper extends BaseMapperX<CmsExamQuestionUncheckedDO> {

    default PageResult<CmsExamQuestionUncheckedDO> selectPage(CmsExamQuestionUncheckedPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                .likeIfPresent(CmsExamQuestionUncheckedDO::getContent, reqVO.getContent())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getCatalog, reqVO.getCatalog())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getCategory, reqVO.getCategory())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getType, reqVO.getType())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getSource, reqVO.getSource())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getAnswerPoint, reqVO.getAnswerPoint())
                .orderByDesc(CmsExamQuestionUncheckedDO::getId));
    }


    void archiveBatch(@Param("ids") List<Long> ids, @Param("columns") String columns);

    void deleteCompletely(@Param("ids") List<Long> ids);

    default List<CmsExamQuestionUncheckedDO> selectListByParentId(Long parentId) {
        if (IdUtils.validate(parentId)) {
            return selectList(new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                    .eqIfPresent(CmsExamQuestionUncheckedDO::getParentId, parentId)
                    .orderByAsc(CmsExamQuestionUncheckedDO::getParentId,
                            CmsExamQuestionUncheckedDO::getParentSonOrder));
        }
        return List.of();
    }

}