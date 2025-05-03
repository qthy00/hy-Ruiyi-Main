package cn.iocoder.yudao.module.cms.service.customForm;

import cn.iocoder.yudao.framework.common.util.image.ImageUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.customForm.rule.ICustomFormLimitRule;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Resource;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CUSTOM_FORM_CANNOT_RESUBMIT;


/**
 * @author Lilia
 * @Description CustomFormApiServiceImpl
 * @date 2025/5/3 09:58
 **/
@Service
@RequiredArgsConstructor
public class CustomFormApiServiceImpl implements ICustomFormApiService {

    private final CmsCustomFormService customFormService;

    private final IModelDataService modelDataService;

    private final CmsResourceService resourceService;

    private final CmsSiteService siteService;

    private final RedissonClient redissonClient;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void submit(CmsCustomFormDO form, Map<String, Object> formData) throws IOException {
        String uuid = MapUtils.getString(formData, CmsCustomFormMetaModelType.FIELD_UUID.getCode());
        RLock lock = redissonClient.getLock("CustomFormSubmit-" + uuid);
        lock.lock();
        try {
            // 唯一提交限制校验
            ICustomFormLimitRule limitRule = customFormService.getLimitRule(form.getRuleLimit());
            if (Objects.nonNull(limitRule)) {
                if (!limitRule.check(form, formData)) {
                    throw exception(CUSTOM_FORM_CANNOT_RESUBMIT);
                }
            }
            // base64图片保存到资源库
            CmsSiteDO site = siteService.getSite(form.getSiteId());
            for (Map.Entry<String, Object> entry : formData.entrySet()) {
                if (ImageUtils.isBase64Image(entry.getValue())) {
                    CmsResourceDO resource = resourceService.addBase64Image(site, entry.getValue().toString());
                    entry.setValue(InternalDataType_Resource.getInternalUrl(resource));
                }
            }
            // 保存数据
            this.modelDataService.saveModelData(form.getModelId(), formData);
        } finally {
            lock.unlock();
        }
    }
}
