package cn.iocoder.yudao.module.cms.service.customForm;

import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;

import java.io.IOException;
import java.util.Map;


/**
 * @author Lilia
 * @Description ICustomFormApiService
 * @date 2025/5/3 09:57
 **/
public interface ICustomFormApiService {

    /**
     * 提交表单数据
     *
     * @param form 表单定义
     * @param formData 表单数据
     * @throws IOException ex
     */
    void submit(CmsCustomFormDO form, Map<String, Object> formData) throws IOException;
}
