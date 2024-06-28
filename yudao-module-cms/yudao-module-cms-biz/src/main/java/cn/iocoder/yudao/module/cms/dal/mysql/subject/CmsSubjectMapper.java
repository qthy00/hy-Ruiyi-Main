package cn.iocoder.yudao.module.cms.dal.mysql.subject;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:05
 **/
/**
 * 科目 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSubjectMapper extends BaseMapperX<CmsSubjectDO> {

    default PageResult<CmsSubjectDO> selectPage(CmsSubjectPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSubjectDO>()
                .likeIfPresent(CmsSubjectDO::getName, reqVO.getName())
                .betweenIfPresent(CmsSubjectDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsSubjectDO::getId));
    }


    List<CmsSubjectRespVO> getSubjectsByCateId(@Param("categoryId") Long categoryId);

}