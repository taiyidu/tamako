package com.taiyidu.taiyidulibrary.domain.dto;

import lombok.Data;
import org.hibernate.validator.constraints.URL;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 文档主表
 */
@Data
public class SaveDocInfoDto implements Serializable {
    @NotBlank(message = "文档标题不能为空")
    @Size(max = 100, message = "文档标题长度不能超过100个字符")
    private String title;

    @Size(max = 500, message = "文档摘要长度不能超过500个字符")
    private String summary;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @NotBlank(message = "文件存储路径不能为空")
    private String fileUrl;

    // 封面可以不传，但如果传了进行校验 (假设是URL格式)
    @URL(message = "封面URL格式不正确")
    private String coverUrl;

    @NotBlank(message = "文件格式不能为空")
    private String fileExt;

    @NotNull(message = "文档页数不能为空")
//    @Min(value = 1, message = "文档页数至少为1")
    private Integer pageCount;

    @NotNull(message = "下载所需积分不能为空")
    @Min(value = 0, message = "下载积分不能为负数")
    private Integer downloadPoints;
}