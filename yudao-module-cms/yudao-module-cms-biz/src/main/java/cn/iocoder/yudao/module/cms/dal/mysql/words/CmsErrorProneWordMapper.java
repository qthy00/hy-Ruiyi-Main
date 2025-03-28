package cn.iocoder.yudao.module.cms.dal.mysql.words;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsErrorProneWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;

/**
 * 易错词 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsErrorProneWordMapper extends BaseMapperX<CmsErrorProneWordDO> {

    default PageResult<CmsErrorProneWordDO> selectPage(CmsErrorProneWordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsErrorProneWordDO>()
                .likeIfPresent(CmsErrorProneWordDO::getWord, reqVO.getWord())
                .orderByDesc(CmsErrorProneWordDO::getId));
    }

}