package cn.iocoder.yudao.module.cms.service.content.application;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsApplicationDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsApplicationDAO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.application.BCmsApplicationMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.application.CmsApplicationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 应用程序详情 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsApplicationServiceImpl implements CmsApplicationService {

    private final BCmsApplicationDAO backupDAO;

    private final CmsApplicationMapper applicationMapper;

    private final BCmsApplicationMapper backupMapper;
    @Override
    public CmsApplicationDAO dao() {
        return new CmsApplicationDAO(applicationMapper, backupMapper, backupDAO);
    }
}