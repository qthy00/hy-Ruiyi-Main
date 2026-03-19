package cn.iocoder.yudao.module.cms.service.content.threeD;

import cn.iocoder.yudao.module.cms.dal.dao.BCms3dModelDAO;
import cn.iocoder.yudao.module.cms.dal.dao.Cms3dModelDAO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.threeD.BCms3dModelMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.threeD.Cms3dModelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 三维模型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class Cms3dModelServiceImpl implements Cms3dModelService {

    private final BCms3dModelDAO backupDAO;

    private final Cms3dModelMapper threeDModelMapper;

    private final BCms3dModelMapper backupMapper;
    @Override
    public Cms3dModelDAO dao() {
        return new Cms3dModelDAO(threeDModelMapper, backupMapper, backupDAO);
    }
}