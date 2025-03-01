package cn.iocoder.yudao.module.cms.dal.mysql.words;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;

/**
 * 热词分组 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsHotWordGroupMapper extends BaseMapperX<CmsHotWordGroupDO> {

    default PageResult<CmsHotWordGroupDO> selectPage(CmsHotWordGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsHotWordGroupDO>()
                .likeIfPresent(CmsHotWordGroupDO::getName, reqVO.getName())
                .orderByAsc(CmsHotWordGroupDO::getSortFlag));
    }

}