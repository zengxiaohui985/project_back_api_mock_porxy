package com.tongbaninfo.mockporxy.common.enums;

import lombok.Getter;

/**
 * <p>
 *
 * @author wangyinghu
 * Date: 2024/1/26
 * Time: 13:51
 * <p>
 */
@Getter
public enum DBType {
    mysql("jdbc:mysql", "mysql"),
    kingbase("jdbc:kingbase", "kingbase"),
    dameng("jdbc:dm", "dameng");

    final String url;
    final String name;

    DBType(String url, String name) {
        this.url = url;
        this.name = name;
    }

    public static String getDBName(String jdbcUrl) {
        for (DBType type : DBType.values()) {
            if (jdbcUrl.startsWith(type.url)) {
                return type.name;
            }
        }
        return "";
    }
}
