package com.tongbaninfo.mockporxy.common.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.ContentType;
import cn.hutool.json.JSONUtil;
import com.tongbaninfo.commons.model.context.Response;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 *
 * @author wangyinghu
 * Date: 2022/7/25
 * Time: 11:09
 * <p>
 */
public class IoUtil {
    private IoUtil() {
    }

    // The image type is always after the "data:" and before the ";base64"
    private static final Pattern pattern = Pattern.compile("data:([^;]+)");

    /**
     * 设置下载文件文件名
     * @param response
     * @param contentType
     * @param filename
     * @throws UnsupportedEncodingException
     */
    public static void setResponseFileHeader(HttpServletResponse response, String contentType, String filename)
            throws UnsupportedEncodingException {
        response.setCharacterEncoding("utf-8");
        response.setContentType(StrUtil.emptyToDefault(contentType, "application/octet-stream"));

        // 对真实文件名进行百分号编码
        String encodedFileName = URLEncoder.encode(filename, "utf-8")
                .replace("\\+", "%20");
        // 组装contentDisposition的值
        String contentDispositionValue = "attachment; filename=" + encodedFileName + ";" + "filename*=" +
                "utf-8''" + encodedFileName;

        response.setHeader("Content-disposition", contentDispositionValue);
    }

    public static void writeResponse(HttpServletResponse response, Response<Object> result) {
        response.setHeader("Cache-Control", "no-store");
        response.setContentType(ContentType.JSON.getValue());
        response.setCharacterEncoding(StandardCharsets.UTF_8.toString());
        try {
            PrintWriter writer = response.getWriter();
            writer.write(JSONUtil.toJsonStr(result));
            writer.flush();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 获取文件名称
     * Content-Disposition: form-data; name="file"; filename="111.pdf"
     *
     * @param disposition
     * @return
     */
    public static String getRealName(String disposition) {
        String disFilenameStr = "filename=";
        if (StrUtil.isBlank(disposition) || !disposition.contains(disFilenameStr)) {
            return IdUtil.fastSimpleUUID();
        }
        String path = disposition.substring(disposition.indexOf(disFilenameStr) + 10, disposition.length() - 1);
        int index = path.lastIndexOf("\\");

        if (index == -1) {
            index = path.lastIndexOf("/");
        }

        return path.substring(index + 1);
    }

    public static InputStream newInputStream(String path) throws IOException {
        return Files.newInputStream(Paths.get(path));
    }

    public static OutputStream newOutputStream(String path) throws IOException {
        return Files.newOutputStream(Paths.get(path));
    }

    public static String getImageType(String base64Image) {
        Matcher matcher = pattern.matcher(base64Image);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
