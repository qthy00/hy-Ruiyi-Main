package cn.iocoder.yudao.module.stat.core;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:11
 **/
@Data
public class StatEvent {

    /**
     * 事件类型
     */
    private String type;

    /**
     * 事件发生时间
     */
    private LocalDateTime evtTime;

    /**
     * 事件自定义参数
     */
    private JsonNode data;

    /**
     * 请求信息
     */
    private RequestEventData requestData;

    public void fillRequestData(HttpServletRequest request) {
        this.requestData = new RequestEventData();
        this.requestData.fill(request);
    }
}
