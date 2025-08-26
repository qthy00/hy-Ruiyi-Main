package cn.iocoder.yudao.module.tools.service.decrypt;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.service.tool.MemberToolZipLogService;
import cn.iocoder.yudao.module.member.service.tool.MemberToolZipMarkService;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipDecryptSaveReqVO;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipMarkPasswordReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptDO;
import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptPasswordDO;
import cn.iocoder.yudao.module.tools.dal.mysql.decrypt.ToolsZipDecryptPasswordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.*;

/**
 * zip压缩包 - 密码列表 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ToolsZipDecryptPasswordServiceImpl implements ToolsZipDecryptPasswordService {

    @Resource
    private ToolsZipDecryptPasswordMapper zipDecryptPasswordMapper;

    @Resource
    private ToolsZipDecryptService zipDecryptService;

    @Resource
    private MemberToolZipLogService toolZipLogService;

    @Resource
    private MemberToolZipMarkService toolZipMarkService;



    private static final int MAX_UPLOAD_COUNT = 100;

    private static final int MAX_MARK_COUNT = 10;

    private static final int MAX_PASSWORD_COUNT = 1;

    private static final int ADD_PASSWORD = 0;

    private static final int MARK_PASSWORD = 1;


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submitZipDecrypt(ToolsZipDecryptSaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        // 1. 校验 MD5 是否存在
        ToolsZipDecryptDO decrypt = zipDecryptService.getZipDecryptByMd5(createReqVO.getMd5Hash());
        // 2. 检查上传权限
        checkUploadPermission(userId, decrypt == null ? null : decrypt.getId());
        // 3. 检查密码有效性
        checkPasswordValidity(createReqVO.getPassword());

        // 4. 处理压缩包记录（新增或更新）
        if (decrypt == null) {
            // 添加压缩包信息
            decrypt = zipDecryptService.createArchiveInfo(createReqVO.getMd5Hash());
        }else {
            // 校验密码是否重复
            checkDuplicatePassword(createReqVO.getMd5Hash(), createReqVO.getPassword());
            // 更新压缩包信息
            zipDecryptService.incrementPasswordCount(decrypt.getId());
        }
        // 5. 添加密码记录
        ToolsZipDecryptPasswordDO password = new ToolsZipDecryptPasswordDO()
                .setMd5Hash(createReqVO.getMd5Hash())
                .setPassword(createReqVO.getPassword())
                .setRemark(createReqVO.getRemark());
        zipDecryptPasswordMapper.insert(password);
        // 6.记录行为日志
        toolZipLogService.recordBehavior(userId, ADD_PASSWORD, decrypt.getId(), ServletUtils.getClientIP());
    }

    @Override
    public List<ToolsZipDecryptPasswordDO> getPasswordsByMd5(String archiveMd5) {
        ToolsZipDecryptDO decrypt = zipDecryptService.getZipDecryptByMd5(archiveMd5);
        if (decrypt == null) {
           return List.of();
        }
        return zipDecryptPasswordMapper.selectList(archiveMd5);
    }

    @Override
    public void markPassword(ToolsZipMarkPasswordReqVO reqVO) {
        Long userId = getLoginUserId();
        // 检查标记权限
        checkMarkPermission(userId);
        // 检查今日是否已修改过
        Boolean marked = toolZipMarkService.checkTodayModified(userId, reqVO.getId());
        if (Boolean.TRUE.equals(marked)) {
            throw exception(ZIP_DECRYPT_PASSWORD_MARK_MODIFIED_LIMIT);
        }

        // 检查密码是否存在
        ToolsZipDecryptPasswordDO password = zipDecryptPasswordMapper.selectById(reqVO.getId());
        if (password == null) {
            throw exception(ZIP_DECRYPT_PASSWORD_NOT_EXISTS);
        }

        // 新增或更新用户标记记录
        Boolean modified = toolZipMarkService.createOrUpdateMark(userId, reqVO.getId(), reqVO.getType(), reqVO.getReason());

        // 更新密码的票数
        updatePasswordVotes(password, reqVO.getType(), modified);

        // 记录行为日志
        toolZipLogService.recordBehavior(userId, MARK_PASSWORD, password.getId(), ServletUtils.getClientIP());


    }

    /**
     * 更新密码的有效/无效投票数
     * @param password 密码记录
     * @param isEffectiveVote type=true表示"有效投票"，false表示"无效投票"
     * @param isModifyExistingVote modified=true表示"修改原有投票"，false表示"新增投票"
     */
    private void updatePasswordVotes(ToolsZipDecryptPasswordDO password,
                                     Boolean isEffectiveVote,
                                     Boolean isModifyExistingVote) {
        // 初始化投票数变化值（默认无变化）
        int validChange = 0;
        int invalidChange = 0;

        if (isModifyExistingVote) {
            // 场景1：修改原有投票（需要抵消之前的投票）
            if (isEffectiveVote) {
                // 原先是无效票，现在改为有效票：有效+1，无效-1
                validChange = 1;
                invalidChange = -1;
            } else {
                // 原先是有效票，现在改为无效票：有效-1，无效+1
                validChange = -1;
                invalidChange = 1;
            }
        } else {
            // 场景2：新增投票（直接累加）
            if (isEffectiveVote) {
                // 新增有效票
                validChange = 1;
            } else {
                // 新增无效票
                invalidChange = 1;
            }
        }

        // 应用投票数变化
        password.setValidCount(password.getValidCount() + validChange);
        password.setInvalidCount(password.getInvalidCount() + invalidChange);
        // 更新状态并保存
        password.updateStatusByVotes();
        zipDecryptPasswordMapper.updateById(password);
    }

    private void checkMarkPermission(Long userId) {
        // 检查单日标记次数
        long todayMarkCount = toolZipLogService.countTodayOperations(userId, MARK_PASSWORD);
        if (todayMarkCount >= MAX_MARK_COUNT) {
            throw exception(ZIP_DECRYPT_PASSWORD_MARK_LIMIT);
        }
    }

    private void checkUploadPermission(Long userId, Long archiveId)  {
        // 检查单日上传次数
        long todayUploadCount = toolZipLogService.countTodayOperations(userId, ADD_PASSWORD);
        if (todayUploadCount >= MAX_UPLOAD_COUNT) {
            throw exception(ZIP_DECRYPT_PASSWORD_UPLOAD_LIMIT);
        }

        if(!IdUtils.validate(archiveId)) return;
        // 检查同一MD5上传次数
        long sameMd5UploadCount = toolZipLogService.countTodaySameMd5Operations(userId, ADD_PASSWORD, archiveId);
        if (sameMd5UploadCount >= MAX_PASSWORD_COUNT) {
            throw exception(ZIP_DECRYPT_PASSWORD_UPLOAD_LIMIT_PER_ZIP);
        }
    }

    /**
     * 检查密码有效性
     */
    private void checkPasswordValidity(String passwordStr) {
        // 检查是否包含敏感词或广告内容
        if (containsInvalidContent(passwordStr)) {
            throw exception(ZIP_DECRYPT_PASSWORD_UPLOAD_NOT_APPROPRIATE);
        }
    }

    /**
     * 检查是否包含无效内容
     */
    private boolean containsInvalidContent(String content) {
        // 可以从数据库或配置文件加载敏感词列表
        String[] invalidKeywords = {"微信", "QQ", "加群", "广告", "网址", "http"};
        for (String keyword : invalidKeywords) {
            if (content.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
    /**
     * 检查是否重复上传
     */
    private void checkDuplicatePassword(String archiveMd5, String passwordStr) {
        ToolsZipDecryptPasswordDO password = zipDecryptPasswordMapper.selectOne(
                ToolsZipDecryptPasswordDO::getMd5Hash, archiveMd5,
                ToolsZipDecryptPasswordDO::getPassword, passwordStr
        );
        if (password != null) {
            throw exception(ZIP_DECRYPT_PASSWORD_EXISTS);
        }
    }

}