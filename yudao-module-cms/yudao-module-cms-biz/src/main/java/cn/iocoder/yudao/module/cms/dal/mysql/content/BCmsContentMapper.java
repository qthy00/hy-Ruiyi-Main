package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
public interface BCmsContentMapper extends BaseMapper<BCmsContent> {
}
