package cn.iocoder.yudao.module.cms.service.content.application;

import cn.iocoder.yudao.module.cms.dal.dao.CmsApplicationDAO;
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

    private final CmsApplicationDAO dao;

    @Override
    public CmsApplicationDAO dao() {
        return dao;
    }
}