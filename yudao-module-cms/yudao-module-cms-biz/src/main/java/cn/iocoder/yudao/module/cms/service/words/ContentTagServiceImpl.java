package cn.iocoder.yudao.module.cms.service.words;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.mysql.words.ContentTagMapper;

/**
 * 内容标签关联 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ContentTagServiceImpl implements ContentTagService {

    @Resource
    private ContentTagMapper contentTagMapper;


}