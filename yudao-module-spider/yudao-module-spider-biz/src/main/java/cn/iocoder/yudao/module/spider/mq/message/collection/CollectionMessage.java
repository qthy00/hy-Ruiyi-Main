package cn.iocoder.yudao.module.spider.mq.message.collection;

import lombok.Data;

import java.io.Serializable;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-29 14:16
 **/
@Data
public class CollectionMessage implements Serializable {

    public static final String QUEUE = "SPIDER_COLLECTION_QUEUE";



}
