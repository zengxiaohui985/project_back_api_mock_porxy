package com.tongbaninfo.mockporxy.boot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongbaninfo.commons.model.context.Response;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiQueryDTO;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiVO;
import com.tongbaninfo.mockporxy.api.dto.zzk.FileUploadVO;
import com.tongbaninfo.mockporxy.core.service.WandaMockAdminService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 万达中台Mock管理Controller
 *
 * @author zengxiaohui
 */
@Api(tags = "万达中台Mock管理")
@RestController
@RequestMapping("/admin/mock/wanda-api")
public class WandaMockAdminController {
    @Resource
    private WandaMockAdminService wandaMockAdminService;

    @ApiOperation("新增配置")
    @PostMapping
    public Response<Long> create(@Valid @RequestBody WandaApiSaveDTO dto) {
        return Response.success(wandaMockAdminService.create(dto));
    }

    @ApiOperation("修改配置")
    @PutMapping("/{id}")
    public Response<Void> update(@PathVariable Long id, @Valid @RequestBody WandaApiSaveDTO dto) {
        dto.setId(id);
        wandaMockAdminService.update(dto);
        return Response.success();
    }

    @ApiOperation("删除配置")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        wandaMockAdminService.delete(id);
        return Response.success();
    }

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public Response<Page<WandaApiVO>> list(WandaApiQueryDTO dto) {
        return Response.success(wandaMockAdminService.query(dto));
    }

    @ApiOperation("查询详情")
    @GetMapping("/{id}")
    public Response<WandaApiVO> detail(@PathVariable Long id) {
        return Response.success(wandaMockAdminService.getById(id));
    }

    @ApiOperation("切换Mock开关")
    @PutMapping("/{id}/mock-status")
    public Response<Void> updateMockStatus(@PathVariable Long id, @RequestParam Integer mockEnabled) {
        wandaMockAdminService.updateMockStatus(id, mockEnabled);
        return Response.success();
    }

    @ApiOperation("上传Mock文件")
    @PostMapping("/upload/file")
    public Response<FileUploadVO> uploadFile(@RequestParam("file") MultipartFile file) {
        return Response.success(wandaMockAdminService.uploadFile(file));
    }
}
