package com.quanxiaoha.weblog.admin.controller;

import com.quanxiaoha.weblog.common.aspect.ApiOperationLog;
import com.quanxiaoha.weblog.common.utils.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@Api(tags = "Admin 文件模块")
@Slf4j
public class AdminFileController {

    @Value("${weblog.upload.path:./uploads/}")
    private String uploadPath;

    @Value("${weblog.upload.url-prefix:http://localhost:8080/uploads/}")
    private String urlPrefix;

    @PostMapping("/file/upload")
    @ApiOperation(value = "上传文件")
    @ApiOperationLog(description = "上传文件")
    public Response uploadFile(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Response.fail();
        }
        try {
            String original = file.getOriginalFilename();
            String ext = "";
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf('.'));
            }
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            File dir = new File(uploadPath + dateDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File dest = new File(dir, fileName);
            file.transferTo(dest);
            String url = urlPrefix + dateDir + "/" + fileName;
            Map<String, Object> map = new HashMap<>();
            map.put("url", url);
            map.put("name", original);
            return Response.success(map);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Response.fail();
        }
    }
}
