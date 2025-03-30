package cn.iocoder.yudao.module.cms.service.siteProperty;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.SitePropertyCateDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.siteProperty.SitePropertyCateMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 站点属性分类 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SitePropertyCateServiceImpl implements SitePropertyCateService {

    @Resource
    private SitePropertyCateMapper sitePropertyCateMapper;

    @Override
    public Long createSitePropertyCate(SitePropertyCateSaveReqVO createReqVO) {
        // 插入
        SitePropertyCateDO sitePropertyCate = BeanUtils.toBean(createReqVO, SitePropertyCateDO.class);
        sitePropertyCateMapper.insert(sitePropertyCate);
        // 返回
        return sitePropertyCate.getId();
    }

    @Override
    public void updateSitePropertyCate(SitePropertyCateSaveReqVO updateReqVO) {
        // 校验存在
        validateSitePropertyCateExists(updateReqVO.getId());
        // 更新
        SitePropertyCateDO updateObj = BeanUtils.toBean(updateReqVO, SitePropertyCateDO.class);
        sitePropertyCateMapper.updateById(updateObj);
    }

    @Override
    public void deleteSitePropertyCate(Long id) {
        // 校验存在
        validateSitePropertyCateExists(id);
        // 删除
        sitePropertyCateMapper.deleteById(id);
    }

    private void validateSitePropertyCateExists(Long id) {
        if (sitePropertyCateMapper.selectById(id) == null) {
            throw exception(SITE_PROPERTY_CATE_NOT_EXISTS);
        }
    }

    @Override
    public SitePropertyCateDO getSitePropertyCate(Long id) {
        return sitePropertyCateMapper.selectById(id);
    }

    @Override
    public List<SitePropertyCateDO> getSitePropertyCateList(Long siteId) {
        List<SitePropertyCateDO> list = sitePropertyCateMapper.selectList(SitePropertyCateDO::getSiteId, siteId);
        if(list == null || list.isEmpty()){
            SitePropertyCateDO sitePropertyCateDO = new SitePropertyCateDO();
            sitePropertyCateDO.setSiteId(siteId);
            sitePropertyCateDO.setCateName("通用");
            sitePropertyCateDO.setCateDesc("通用");
            sitePropertyCateMapper.insert(sitePropertyCateDO);
            list = new ArrayList<>();
            list.add(sitePropertyCateDO);
        }
        return list;
    }

}