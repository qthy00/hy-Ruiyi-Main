package cn.iocoder.yudao.module.cms.dal.mysql.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;


/**
 * 考试类信息主表 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsQuestionMapper")
public interface BCmsQuestionMapper extends BaseMapperX<BCmsQuestionDO> {
    default PageResult<BCmsQuestionDO> selectPage(CmsQuestionPageReqVO reqVO) {

        MPJLambdaWrapper<BCmsQuestionDO> query = new MPJLambdaWrapper<BCmsQuestionDO>()
                .select(CmsQuestionDO::getContentId, CmsQuestionDO::getNum, CmsQuestionDO::getCorrectNum, CmsQuestionDO::getType)
                .eqIfExists(BCmsQuestionDO::getSiteId, reqVO.getSiteId())
                .eqIfExists(BCmsQuestionDO::getType, reqVO.getType())
                .likeIfExists(BCmsQuestionDO::getContent, reqVO.getContent())
                .groupBy(CmsQuestionDO::getContentId)
                .orderByDesc(BCmsQuestionDO::getContentId);

        if(reqVO.getCategoryId() != null){
            query.innerJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsQuestionDO::getContentId)
                    .eq(CmsContentAssignDO::getCategoryId, reqVO.getCategoryId());
        }
        return selectJoinPage(reqVO, BCmsQuestionDO.class, query);
    }
}