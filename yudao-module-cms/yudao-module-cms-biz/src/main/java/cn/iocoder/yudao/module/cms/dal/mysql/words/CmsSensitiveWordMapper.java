package cn.iocoder.yudao.module.cms.dal.mysql.words;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsSensitiveWordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;

/**
 * 敏感词 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSensitiveWordMapper extends BaseMapperX<CmsSensitiveWordDO> {

    default PageResult<CmsSensitiveWordDO> selectPage(CmsSensitiveWordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSensitiveWordDO>()
                .likeIfPresent(CmsSensitiveWordDO::getWord, reqVO.getWord())
                .orderByDesc(CmsSensitiveWordDO::getId));
    }

}