package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentDeleteReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsContentServiceImpl implements CmsContentService {

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Long createContent(CmsContentNewsSaveReqVO createReqVO) throws IllegalAccessException {
        // 插入
        CmsContentDO content = BeanUtils.toBean(createReqVO, CmsContentDO.class);
        Long userId = WebFrameworkUtils.getLoginUserId();
        if (userId != null) {
            content.setCreator(userId.toString());
        }
        // 返回
        return insertContent(content, createReqVO.getTableName());
    }

    @Override
    public void updateContent(CmsContentNewsSaveReqVO updateReqVO) throws IllegalAccessException {
        // 校验存在
        validateInfoNewsSoftPublishExists(updateReqVO.getId(), updateReqVO.getTableName());
        // 更新
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        Long userId = WebFrameworkUtils.getLoginUserId();
        if (userId != null) {
            updateObj.setUpdater(userId.toString());
        }
        cmsContentMapper.updateContent(updateObj, updateReqVO.getTableName());
    }

    @Override
    public void deleteContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()){
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.deleteContent(id, deleteReqVO.getTableName(), userId);
        }
    }

    @Override
    public void deleteRecycleContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()){
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            cmsContentMapper.deleteRecycleContent(id, deleteReqVO.getTableName());
        }

    }

    private void validateInfoNewsSoftPublishExists(Long id, String tableName) {
        if (cmsContentMapper.getContentDetail(id, tableName) == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentDO getContentDetail(Long id, String tableName) {
        return cmsContentMapper.getContentDetail(id, tableName);
    }

    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        List<CmsContentDO> records = cmsContentMapper.selectByColumnId(pageReqVO, tableName);
        long total = records.size();
        return new PageResult<>(records, total);
        //return cmsContentMapper.selectByColumnId(pageReqVO);
    }

    @Override
    public PageResult<CmsContentDO> getRecycleContent(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        List<CmsContentDO> records = cmsContentMapper.selectRecycleContent(pageReqVO, tableName);
        long total = records.size();
        return new PageResult<>(records, total);
        //return cmsContentMapper.selectRecycleContent(pageReqVO);
    }

    @Override
    public void restoreContent(CmsContentDeleteReqVO updateReqVO) {
        for (Long id : updateReqVO.getIds()){
            // 校验存在
            validateInfoNewsSoftPublishExists(id, updateReqVO.getTableName());
            // 还原
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.restoreContent(id, updateReqVO.getTableName(), userId);
        }
    }

    @Override
    public Long insertContent(CmsContentDO content, String tableName) throws IllegalAccessException {
        return cmsContentMapper.insertContent(content, tableName, jdbcTemplate);
    }

}