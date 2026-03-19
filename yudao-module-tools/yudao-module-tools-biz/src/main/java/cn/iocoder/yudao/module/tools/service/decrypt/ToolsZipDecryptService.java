package cn.iocoder.yudao.module.tools.service.decrypt;

import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptDO;
import jakarta.validation.constraints.NotEmpty;

/**
 * zip压缩包 - md5记录 Service 接口
 *
 * @author Lilia
 */
public interface ToolsZipDecryptService {

    ToolsZipDecryptDO getZipDecryptByMd5(@NotEmpty String md5Hash);

    ToolsZipDecryptDO createArchiveInfo(@NotEmpty String md5Hash);

    void incrementPasswordCount(Long id);
}