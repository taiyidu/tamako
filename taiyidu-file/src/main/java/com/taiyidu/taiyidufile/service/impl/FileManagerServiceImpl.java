package com.taiyidu.taiyidufile.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taiyidu.taiyiducommon.constant.UserContext;
import com.taiyidu.taiyiducommon.exception.BusinessException;
import com.taiyidu.taiyidufile.domain.dto.FileUploadDto;
import com.taiyidu.taiyidufile.domain.dto.ShowDocFileDto;
import com.taiyidu.taiyidufile.domain.po.DocFile;
import com.taiyidu.taiyidufile.mapper.DocFileMapper;
import com.taiyidu.taiyidufile.service.FileManagerService;
import com.taiyidu.taiyidufile.utils.OssUtil;
import io.netty.util.internal.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.bouncycastle.asn1.x500.style.RFC4519Style.name;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileManagerServiceImpl implements FileManagerService {
    private final OssUtil ossUtil;
    private final DocFileMapper docFileMapper;
    /**
     * 上传文件致aliyunoss的方法
     * @param file 文件
     * @param bizType 业务类型 book cover
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileUploadDto uploadFile(MultipartFile file, String bizType) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("没有上传文件");
        }

        // 1. 校验 bizType 并映射到 OSS 目录
        String dirPrefix;
        if ("Book".equalsIgnoreCase(bizType)) {
            dirPrefix = "bookresource/";
        } else if ("Cover".equalsIgnoreCase(bizType)) {
            dirPrefix = "bookpictures/";
        } else {
            // 如果传了空，或者传了不支持的类型，抛出异常
            throw new BusinessException("业务类型错误，只支持 Book 或 Cover");
        }

        // 2. 生成 OSS 对象名 (例如：bookresource/2026/12/04/uuid.pdf)
        String originalName = file.getOriginalFilename();
        String ext = getExtension(originalName);
        String objectName = dirPrefix
                + UUID.randomUUID().toString().replace("-", "") + "." + ext;

        // 3. 上传（try-with-resources 保证流关闭）
        try (InputStream in = file.getInputStream()) {
            ossUtil.upload(objectName, in, file.getSize(), file.getContentType());
        } catch (IOException e) {
            throw new BusinessException("文件上传失败");
        }



        //向数据库表中写操作记录
        DocFile docFile = new DocFile();
        docFile.setCreateTime(LocalDateTime.now());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new BusinessException(401,"用户未登录");
        }
        String principalStr = String.valueOf(auth.getPrincipal());
        docFile.setUploaderId(Long.valueOf(principalStr));
        docFile.setFileUrl(ossUtil.buildPublicUrl(objectName));
        docFile.setFileType(bizType.equals("BOOK") ? 1 : 2);
        docFile.setFileSize(file.getSize());
        docFile.setOriginalName(originalName);
        docFile.setFileMd5( DigestUtil.md5Hex(objectName));
        docFile.setIsDeleted(0);
        docFile.setFileExt(ext);
        docFileMapper.insert(docFile);


        //向前端展示的文件
        FileUploadDto fileUploadDto = new FileUploadDto();
        fileUploadDto.setFileKey(ossUtil.buildPublicUrl(objectName));
        //返回上传的结果
        return fileUploadDto;
    }
    private String getExtension(String name) {
        int i = name == null ? -1 : name.lastIndexOf('.');
        return (i > 0 && i < name.length() - 1) ? name.substring(i + 1).toLowerCase() : "bin";
    }

    @Override
    public List<ShowDocFileDto> showUploadList() {
        LambdaQueryWrapper<DocFile> docFileLambdaQueryWrapper = new LambdaQueryWrapper<>();
        docFileLambdaQueryWrapper.eq(DocFile::getUploaderId, UserContext.getUserId());
        docFileLambdaQueryWrapper.eq(DocFile::getFileType, 1);//展示的只有书籍
        List<DocFile> docFiles = docFileMapper.selectList(docFileLambdaQueryWrapper);
        return BeanUtil.copyToList(docFiles, ShowDocFileDto.class);
    }
}
