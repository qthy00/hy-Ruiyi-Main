package cn.iocoder.yudao.module.spider.service.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestListRespVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestRespVO;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.UrlPropertiesVO;
import org.springframework.scheduling.annotation.Async;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 6:23
 **/
public interface SpiderTaskService {

    /**
     * 测试采集规则
     * @param reqVO 包含测试地址和采集规则列表
     * @return 返回结果集
     */
    List<SpiderTaskTestRespVO> getTaskTest(SpiderTaskTestReqVO reqVO) throws IOException, NoSuchAlgorithmException;

    /**
     * 启动任务
     *
     * @param taskId 任务id
     */
    void startTask(Integer taskId, Long userId) throws InterruptedException;


    @Async
    void startCollection(Integer taskId, Long userId, Boolean isResume);

    /**
     * 暂停任务
     *
     * @param taskId 任务id
     */
    void pauseTask(Integer taskId);

    /**
     * 恢复任务
     *
     * @param taskId 任务id
     */
    void resumeTask(Integer taskId, Long userId);
    /**
     * 停止任务
     *
     * @param taskId 任务id
     */
    void stopTask(Integer taskId);

    List<SpiderTaskTestListRespVO> getTaskTestList(UrlPropertiesVO reqVO);

    void clearCollectionData(Integer taskId);

    List<SpiderTaskTestRespVO> getSingleCollect(Integer taskId, String targetUrl) throws IOException, NoSuchAlgorithmException;
}
