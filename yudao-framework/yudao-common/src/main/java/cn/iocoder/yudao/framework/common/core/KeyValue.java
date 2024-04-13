package cn.iocoder.yudao.framework.common.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * @author 好游-叶福东
 * @date 2024年04月12日 7:36
 *
 *  代码说明：
 *      1.Key Value 的键值对
 *      2.
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
public class KeyValue<K, V> implements Serializable {

    private K key;
    private V value;

}
