/*
 *  Copyright (C) [2024] smartboot [zhengjunweimail@163.com]
 *
 *  企业用户未经smartboot组织特别许可，需遵循Apache-2.0开源协议合理合法使用本项目。
 *
 *   Enterprise users are required to use this project reasonably
 *   and legally in accordance with the Apache-2.0 open source agreement
 *  without special permission from the smartboot organization.
 */

package tech.smartboot.feat.cloud.aot.value;

import com.alibaba.fastjson2.JSONArray;
import tech.smartboot.feat.core.common.exception.FeatException;

import javax.lang.model.element.Element;
import java.util.List;

/**
 * @author 三刀 zhengjunweimail@163.com
 * @version v1.0 5/27/25
 */
abstract class AbstractSerializer {


    public abstract String serialize(Element field, Object paramValue);


    protected String toString(String str) {
        return "\"" + str.replace("\\", "\\\\").replace("\n", "\\n").replace("\"", "\\\"") + "\"";
    }

    /**
     * 将任意列表型结果规整为 {@link JSONArray}。
     * <p>
     * JSONPath.eval 在某些路径/解析路径下可能返回 {@link java.util.ArrayList} 而非 {@link JSONArray}，
     * 直接强转会抛 ClassCastException。这里做一次兼容转换，保证下游取值语义一致。
     *
     * @param value JSONPath.eval 返回的任意对象
     * @return 可安全按 JSONArray 取值的对象
     */
    protected JSONArray toJsonArray(Object value) {
        if (value instanceof JSONArray) {
            return (JSONArray) value;
        }
        if (value instanceof List) {
            return new JSONArray((List<?>) value);
        }
        throw new FeatException("compiler err: expected JSON array but got [ " + value + " ]");
    }
}
