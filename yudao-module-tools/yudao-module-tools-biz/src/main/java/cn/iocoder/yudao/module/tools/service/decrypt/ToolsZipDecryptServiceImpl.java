package cn.iocoder.yudao.module.tools.service.decrypt;

import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptDO;
import cn.iocoder.yudao.module.tools.dal.mysql.decrypt.ToolsZipDecryptMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * zip压缩包 - md5记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ToolsZipDecryptServiceImpl implements ToolsZipDecryptService {

    @Resource
    private ToolsZipDecryptMapper zipDecryptMapper;


    @Override
    public ToolsZipDecryptDO getZipDecryptByMd5(String md5Hash) {
        return zipDecryptMapper.selectOne(ToolsZipDecryptDO::getMd5Hash, md5Hash);
    }

    @Override
    public ToolsZipDecryptDO createArchiveInfo(String md5Hash) {
        ToolsZipDecryptDO decrypt = new ToolsZipDecryptDO()
                .setMd5Hash(md5Hash)
                .setTotalPasswords(1);
        zipDecryptMapper.insert(decrypt);
        return decrypt;
    }

    @Override
    public void incrementPasswordCount(Long id) {
        zipDecryptMapper.incrementPasswordCount(id);
    }

}