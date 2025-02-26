package cn.iocoder.yudao.module.cms.service.advertisement;

import cn.iocoder.yudao.module.cms.fixed.PageWidgetStatus;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsPageWidgetMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 页面部件 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsPageWidgetServiceImpl implements CmsPageWidgetService {

    @Resource
    private CmsPageWidgetMapper pageWidgetMapper;

    @Resource
    private AdSpacePageWidgetType pageWidgetType;

    @Override
    public void savePageWidget(CmsPageWidgetDO pageWidgetEntity) {
        pageWidgetMapper.insert(pageWidgetEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPageWidget(CmsPageWidgetSaveReqVO createReqVO) {

        CmsPageWidgetDO pageWidget = BeanUtils.toBean(createReqVO, CmsPageWidgetDO.class);
        // 校验编码是否唯一
        checkCodeUnique(pageWidget.getSiteId(), pageWidget.getCode(), null);

        pageWidget.setType(pageWidgetType.getId());
        pageWidget.setStatus(Integer.valueOf(PageWidgetStatus.DRAFT));
        pageWidgetMapper.insert(pageWidget);
        // 返回
        return pageWidget.getId();
    }

    @Override
    public void updatePageWidget(CmsPageWidgetSaveReqVO updateReqVO) {
        // 校验存在
        validatePageWidgetExists(updateReqVO.getId());
        // 更新
        CmsPageWidgetDO updateObj = BeanUtils.toBean(updateReqVO, CmsPageWidgetDO.class);
        pageWidgetMapper.updateById(updateObj);
    }

    @Override
    public void editPageWidget(CmsPageWidgetDO pageWidgetEntity) {
        pageWidgetMapper.updateById(pageWidgetEntity);
    }

    @Override
    public void deletePageWidget(Long id) {
        // 校验存在
        validatePageWidgetExists(id);
        // 删除
        pageWidgetMapper.deleteById(id);
    }

    private void validatePageWidgetExists(Long id) {
        if (pageWidgetMapper.selectById(id) == null) {
            throw exception(PAGE_WIDGET_NOT_EXISTS);
        }
    }


    public void checkCodeUnique(Long siteId, String code, Long pageWidgetId) {
        Long count = pageWidgetMapper.selectCount(new LambdaQueryWrapper<CmsPageWidgetDO>()
                .eq(CmsPageWidgetDO::getSiteId, siteId)
                .eq(CmsPageWidgetDO::getCode, code)
                .ne(pageWidgetId != null && pageWidgetId > 0, CmsPageWidgetDO::getId, pageWidgetId));

        if (count > 0) {
            throw exception(PAGE_WIDGET_DATA_CONFLICT, "code: " + code);
        }
    }

    @Override
    public CmsPageWidgetDO getPageWidget(Long id) {
        return pageWidgetMapper.selectById(id);
    }

    @Override
    public PageResult<CmsPageWidgetDO> getPageWidgetPage(CmsPageWidgetPageReqVO pageReqVO) {
        return pageWidgetMapper.selectPage(pageReqVO);
    }


}