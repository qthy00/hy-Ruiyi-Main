package cn.iocoder.yudao.module.cms.dal.mysql.content.article;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 文章详情 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsAudioMapper")
public interface CmsArticleMapper extends BaseMapperX<CmsArticleDO> {

}