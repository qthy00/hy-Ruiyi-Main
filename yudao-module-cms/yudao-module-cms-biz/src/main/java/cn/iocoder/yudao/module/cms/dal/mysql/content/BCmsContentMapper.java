package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import jakarta.validation.Valid;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 17:29
 **/
@Primary
@Mapper
@Component("bCmsContentMapper")
public interface BCmsContentMapper extends BaseMapperX<BCmsContent> {

    default PageResult<BCmsContent> selectPage(CmsContentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BCmsContent>()
                .eqIfPresent(BCmsContent::getCatalogId, reqVO.getCatalogId())
                .eqIfPresent(BCmsContent::getContentType, reqVO.getContentType())
                .likeIfPresent(BCmsContent::getTitle, reqVO.getTitle())
                .likeIfPresent(BCmsContent::getSubTitle, reqVO.getSubTitle())
                .eqIfPresent(BCmsContent::getStatus, reqVO.getStatus())
                .eqIfPresent(BCmsContent::getOriginal, reqVO.getOriginal())
                .orderByDesc(BCmsContent::getId));
    }
}
