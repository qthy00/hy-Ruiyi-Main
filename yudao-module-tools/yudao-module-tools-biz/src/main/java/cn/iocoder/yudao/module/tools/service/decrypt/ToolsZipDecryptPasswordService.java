package cn.iocoder.yudao.module.tools.service.decrypt;

import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipDecryptSaveReqVO;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipMarkPasswordReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptPasswordDO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * zip压缩包 - 密码列表 Service 接口
 *
 * @author Lilia
 */
public interface ToolsZipDecryptPasswordService {

    /**
     * 上传密码
     * @param createReqVO 密码信息
     */
    @Transactional(rollbackFor = Exception.class)
    void submitZipDecrypt(ToolsZipDecryptSaveReqVO createReqVO);


    /**
     * 根据MD5查询密码列表
     * @param archiveMd5 压缩包MD5
     * @return 密码列表
     */
    List<ToolsZipDecryptPasswordDO> getPasswordsByMd5(String archiveMd5);

    void markPassword(ToolsZipMarkPasswordReqVO reqVO);
}