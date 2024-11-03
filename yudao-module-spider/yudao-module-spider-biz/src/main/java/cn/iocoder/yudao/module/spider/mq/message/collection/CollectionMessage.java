package cn.iocoder.yudao.module.spider.mq.message.collection;

import cn.iocoder.yudao.module.spider.enums.CollectionStatus;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-29 14:16
 **/
@Data
public class CollectionMessage implements Serializable {

    public static final String QUEUE = "SPIDER_COLLECTION_QUEUE";

    private Integer taskId;
    private String taskName;
    private Long userId;
    private CollectionStatus status;
    private Integer progress;
}
