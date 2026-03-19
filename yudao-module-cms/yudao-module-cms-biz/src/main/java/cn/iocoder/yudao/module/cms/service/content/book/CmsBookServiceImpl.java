package cn.iocoder.yudao.module.cms.service.content.book;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsBookDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsBookDAO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.book.BCmsBookMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.book.CmsBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 图书模型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsBookServiceImpl implements CmsBookService {

    private final BCmsBookDAO backupDAO;

    private final CmsBookMapper bookMapper;

    private final BCmsBookMapper backupMapper;

    @Override
    public CmsBookDAO dao() {
        return new CmsBookDAO(bookMapper, backupMapper, backupDAO);
    }
}