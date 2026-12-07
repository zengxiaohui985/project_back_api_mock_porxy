package com.tongbaninfo.mockporxy.boot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongbaninfo.commons.model.context.Response;
import com.tongbaninfo.mockporxy.api.dto.zzk.FileUploadVO;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateQueryDTO;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateVO;
import com.tongbaninfo.mockporxy.core.service.IFileStorageService;
import com.tongbaninfo.mockporxy.core.service.ZzkCertMockAdminService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 证照库Mock管理Controller
 *
 * @author zengxiaohui
 */
@Api(tags = "证照库Mock管理")
@RestController
@RequestMapping("/admin/mock/zzk-cert")
public class ZzkCertMockAdminController {
    @Resource
    private ZzkCertMockAdminService zzkCertMockAdminService;

    @Resource
    private IFileStorageService fileStorageService;

    @Value("${mock.file.max-size:10485760}")
    private Long maxFileSize;

    @ApiOperation("新增模板")
    @PostMapping
    public Response<Long> create(@Valid @RequestBody ZzkCertTemplateSaveDTO dto) {
        return Response.success(zzkCertMockAdminService.create(dto));
    }

    @ApiOperation("修改模板")
    @PutMapping("/{id}")
    public Response<Void> update(@PathVariable Long id, @Valid @RequestBody ZzkCertTemplateSaveDTO dto) {
        dto.setId(id);
        zzkCertMockAdminService.update(dto);
        return Response.success();
    }

    @ApiOperation("删除模板")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        zzkCertMockAdminService.delete(id);
        return Response.success();
    }

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public Response<Page<ZzkCertTemplateVO>> list(ZzkCertTemplateQueryDTO dto) {
        return Response.success(zzkCertMockAdminService.query(dto));
    }

    @ApiOperation("查询详情")
    @GetMapping("/{id}")
    public Response<ZzkCertTemplateVO> detail(@PathVariable Long id) {
        return Response.success(zzkCertMockAdminService.getById(id));
    }

    @ApiOperation("切换Mock开关")
    @PutMapping("/{id}/mock-status")
    public Response<Void> updateMockStatus(@PathVariable Long id, @RequestParam Integer mockEnabled) {
        zzkCertMockAdminService.updateMockStatus(id, mockEnabled);
        return Response.success();
    }

    @ApiOperation("上传证照图片")
    @PostMapping("/upload/image")
    public Response<FileUploadVO> uploadImage(@RequestParam("file") MultipartFile file) {
        validateFile(file, "image/");
        return Response.success(upload(file));
    }

    @ApiOperation("上传派生PDF")
    @PostMapping("/upload/pdf")
    public Response<FileUploadVO> uploadPdf(@RequestParam("file") MultipartFile file) {
        validateFile(file, "application/pdf");
        return Response.success(upload(file));
    }

    private FileUploadVO upload(MultipartFile file) {
        String fileId = fileStorageService.upload(file);
        FileUploadVO vo = new FileUploadVO();
        vo.setFileId(fileId);
        vo.setFileName(file.getOriginalFilename());
        vo.setContentType(file.getContentType());
        return vo;
    }

    private void validateFile(MultipartFile file, String contentTypePrefix) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("文件大小超过限制");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith(contentTypePrefix)) {
            throw new IllegalArgumentException("文件类型不支持");
        }
    }
}
