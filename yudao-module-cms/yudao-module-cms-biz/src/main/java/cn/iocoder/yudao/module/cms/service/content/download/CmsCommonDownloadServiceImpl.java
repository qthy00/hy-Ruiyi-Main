package cn.iocoder.yudao.module.cms.service.content.download;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsCommonDownloadDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsCommonDownloadDAO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.download.BCmsCommonDownloadMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.download.CmsCommonDownloadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 通用下载模型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsCommonDownloadServiceImpl implements CmsCommonDownloadService {

    private final BCmsCommonDownloadDAO backupDAO;

    private final CmsCommonDownloadMapper commonDownloadMapper;

    private final BCmsCommonDownloadMapper backupMapper;
    @Override
    public CmsCommonDownloadDAO dao() {
        return new CmsCommonDownloadDAO(commonDownloadMapper, backupMapper, backupDAO);
    }
}