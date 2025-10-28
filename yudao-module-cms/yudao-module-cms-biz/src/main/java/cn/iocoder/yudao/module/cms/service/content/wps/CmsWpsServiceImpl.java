package cn.iocoder.yudao.module.cms.service.content.wps;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsWpsDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsWpsDAO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.wps.BCmsWpsMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.wps.CmsWpsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 办公文档模型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsWpsServiceImpl implements CmsWpsService {

    private final BCmsWpsDAO backupDAO;

    private final CmsWpsMapper wpsMapper;

    private final BCmsWpsMapper backupMapper;
    @Override
    public CmsWpsDAO dao() {
        return new CmsWpsDAO(wpsMapper, backupMapper, backupDAO);
    }
}