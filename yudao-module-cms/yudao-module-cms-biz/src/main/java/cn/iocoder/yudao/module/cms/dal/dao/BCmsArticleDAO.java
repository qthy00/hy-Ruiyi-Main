package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.BCmsArticle;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.BCmsArticleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/2 07:02
 **/
@Component
@RequiredArgsConstructor
public class BCmsArticleDAO extends ServiceImpl<BCmsArticleMapper, BCmsArticle> {
}
