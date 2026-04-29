package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.FileUpload;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileUploadMapper {

    FileUpload selectById(@Param("id") Long id);

    List<FileUpload> selectList(@Param("module") String module,
                                  @Param("businessId") Long businessId,
                                  @Param("fileType") String fileType);

    int insert(FileUpload fileUpload);

    int deleteById(@Param("id") Long id);

    int deleteByBusinessId(@Param("module") String module, @Param("businessId") Long businessId);
}
