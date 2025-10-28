package cn.iocoder.yudao.module.cms.service.content.code;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsCodeDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsCodeDAO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.code.BCmsCodeMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.code.CmsCodeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 开发源码 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsCodeServiceImpl implements CmsCodeService {

    private final BCmsCodeDAO backupDAO;

    private final CmsCodeMapper codeMapper;

    private final BCmsCodeMapper backupMapper;
    @Override
    public CmsCodeDAO dao() {
        return new CmsCodeDAO(codeMapper, backupMapper, backupDAO);
    }
}