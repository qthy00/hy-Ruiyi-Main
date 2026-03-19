package cn.iocoder.yudao.module.cms.dal.mysql.content.article;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.BCmsArticle;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 文章详情 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsArticleMapper")
public interface BCmsArticleMapper extends BaseMapper<BCmsArticle> {

}