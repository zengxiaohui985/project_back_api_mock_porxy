package com.tongbaninfo.mockporxy.common.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import java.beans.PropertyEditorSupport;

/**
 * User: wang_yinghu
 * Date: 14-10-20
 * Time: 下午4:42
 *
 * @author wangyh
 */
@Slf4j
@SuppressWarnings("all")
public class CustomDateEditor extends PropertyEditorSupport {

    @Override
    public void setAsText(String text) {
        if (StrUtil.isNotBlank(text) && !"null".equals(text)) {
            try {
                setValue(LocalDateTimeUtil.of(DateUtil.parse(text)));
            } catch (Exception e) {
                e.printStackTrace();
                log.error(e.getMessage());
            }
        } else {
            setValue(null);
        }
    }
}
