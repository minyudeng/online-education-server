package net.dmy.fileserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.fileserver.model.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件信息Mapper接口
 */
@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {

}