package cn.iocoder.yudao.module.spider.enums;

import lombok.Getter;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-31 15:47
 **/
@Getter
public enum CollectionStatus {
    NOT_COLLECTED(0),
    IN_PROGRESS(1),
    COMPLETED(2),
    FAILED(2);

    private final int value;
    CollectionStatus(int value) { this.value = value; }
}
