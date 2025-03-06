package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsArticle;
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
@Component("bCmsArticleMapper")
public interface BCmsArticleMapper extends BaseMapper<BCmsArticle> {

}