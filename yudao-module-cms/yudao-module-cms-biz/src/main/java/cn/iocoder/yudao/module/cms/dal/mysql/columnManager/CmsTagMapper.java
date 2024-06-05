package cn.iocoder.yudao.module.cms.dal.mysql.columnManager;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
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
public interface CmsTagMapper extends BaseMapperX<CmsTagDO> {

    default PageResult<CmsTagDO> selectPage(CmsTagPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsTagDO>()
                .likeIfPresent(CmsTagDO::getName, reqVO.getName())
                .betweenIfPresent(CmsTagDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsTagDO::getId));
    }


    List<CmsTagRespVO> getTagsById(@Param("columnId") Long columnId, @Param("siteId") Long siteId);

}