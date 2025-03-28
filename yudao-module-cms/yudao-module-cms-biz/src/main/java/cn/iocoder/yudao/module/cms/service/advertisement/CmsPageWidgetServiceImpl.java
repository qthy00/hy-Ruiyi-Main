package cn.iocoder.yudao.module.cms.service.advertisement;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.redis.PageWidgetMonitoredDAO;
import cn.iocoder.yudao.module.cms.fixed.PageWidgetStatus;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsPageWidgetMapper;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 页面部件 Service 实现类
 *
 * @author Lilia
 */
@Service
@RequiredArgsConstructor
public class CmsPageWidgetServiceImpl implements CmsPageWidgetService {

    private final CmsPageWidgetMapper pageWidgetMapper;

    private final AdSpacePageWidgetType pageWidgetType;

    private final Map<String, IPageWidgetType> pageWidgetTypes;

    private final PageWidgetMonitoredDAO pageWidgetCache;



    @Override
    public void savePageWidget(CmsPageWidgetDO pageWidgetEntity) {
        pageWidgetMapper.insert(pageWidgetEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPageWidget(CmsPageWidgetSaveReqVO createReqVO) {

        CmsPageWidgetDO pageWidget = BeanUtils.toBean(createReqVO, CmsPageWidgetDO.class);
        IPageWidget pw = pageWidgetType.newInstance();
        pw.setPageWidgetEntity(pageWidget);
        pw.getPageWidgetEntity().setSiteId(createReqVO.getSiteId());
        // 校验编码是否唯一
        checkCodeUnique(pageWidget.getSiteId(), pageWidget.getCode(), null);
        pw.add();
    }

    @Override
    public void updatePageWidget(CmsPageWidgetSaveReqVO updateReqVO) {
        // 校验存在
        validatePageWidgetExists(updateReqVO.getId());
        // 更新
        CmsPageWidgetDO pageWidget = BeanUtils.toBean(updateReqVO, CmsPageWidgetDO.class);
        IPageWidget pw = pageWidgetType.newInstance();
        pw.setPageWidgetEntity(pageWidget);
        // 校验编码是否唯一
        checkCodeUnique(pageWidget.getSiteId(), pageWidget.getCode(), updateReqVO.getId());
        pw.save();
        pageWidgetCache.delete(pageWidget.getSiteId(), pageWidget.getCode());
    }

    @Override
    public void editPageWidget(CmsPageWidgetDO pageWidgetEntity) {
        pageWidgetMapper.updateById(pageWidgetEntity);
    }

    @Override
    public void updatePageWidgetBatch(List<CmsPageWidgetDO> pageWidgets) {
        pageWidgetMapper.updateBatch(pageWidgets);
    }

    @Override
    public void deletePageWidget(Long id) {
        // 校验存在
        CmsPageWidgetDO pageWidget = pageWidgetMapper.selectById(id);
        IPageWidgetType pwt = this.getPageWidgetType(pageWidget.getType());
        IPageWidget pw = pwt.loadPageWidget(pageWidget);
        pw.delete();
        pageWidgetCache.delete(pageWidget.getSiteId(), pageWidget.getCode());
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
        CmsPageWidgetDO widgetDO = pageWidgetMapper.selectById(id);
        if(widgetDO == null){
            throw exception(PAGE_WIDGET_NOT_EXISTS);
        }
        return widgetDO;
    }

    @Override
    public CmsPageWidgetDO getPageWidget(Long siteId, String code) {
        return pageWidgetCache.get(siteId, code);
    }

    @Override
    public PageResult<CmsPageWidgetDO> getPageWidgetPage(CmsPageWidgetPageReqVO pageReqVO) {
        return pageWidgetMapper.selectPage(pageReqVO);
    }

    @Override
    public IPageWidgetType getPageWidgetType(String type) {
        IPageWidgetType pwt = pageWidgetTypes.get(IPageWidgetType.BEAN_NAME_PREFIX + type);
        if(pwt == null){
            throw exception(UNSUPPORTED_PAGE_WIDGET_TYPE, type);
        }
        return pwt;
    }

    @Override
    public CmsPageWidgetDO getOne(CmsPageWidgetPageReqVO cmsPageWidgetPageReqVO) {
        return pageWidgetMapper.selectOne(new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .eqIfPresent(CmsPageWidgetDO::getSiteId, cmsPageWidgetPageReqVO.getSiteId())
                .eqIfPresent(CmsPageWidgetDO::getCode, cmsPageWidgetPageReqVO.getCode()));
    }

    @Override
    public void deletePageWidgetsByCatalog(String ancestors) {
        List<CmsPageWidgetDO> list = pageWidgetMapper.selectList(new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .likeRight(CmsPageWidgetDO::getCatalogAncestors, ancestors));
        for (int i = 0; i < list.size(); i++) {
            CmsPageWidgetDO pageWidget = list.get(i);
            AsyncTaskManager.setTaskProgressInfo((i * 100) / list.size(), "正在删除页面部件：" + i + " / " + list.size());
            IPageWidgetType pwt = this.getPageWidgetType(pageWidget.getType());
            IPageWidget pw = pwt.loadPageWidget(pageWidget);
            pw.delete();
            this.pageWidgetCache.delete(pageWidget.getSiteId(), pageWidget.getCode());
        }
    }

    @Override
    public void deletePageWidgetBySiteId(Long siteId) {
        pageWidgetMapper.delete(CmsPageWidgetDO::getSiteId, siteId);
    }

    @Override
    public List<CmsPageWidgetDO> selectListByQuery(LambdaQueryWrapperX<CmsPageWidgetDO> query) {
        return pageWidgetMapper.selectList(query);
    }

    @Override
    public void publishPageWidgets(List<Long> adSpaceIds) {
        List<CmsPageWidgetDO> pageWidgets = pageWidgetMapper.selectList(CmsPageWidgetDO::getId, adSpaceIds);
        for (CmsPageWidgetDO pageWidget : pageWidgets) {
            IPageWidgetType pwt = this.getPageWidgetType(pageWidget.getType());
            IPageWidget pw = pwt.loadPageWidget(pageWidget);
            pw.publish();
        }
    }


}