package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.List;

/**
 * 课程分类实体类
 * 用于管理在线教育平台的课程分类信息
 * @author dmy
 */
@Data
public class CourseCategory {

  /**
   * 分类ID，主键，自增
   */
  @TableId(type = IdType.AUTO)
  private long id;

  /**
   * 分类名称
   */
  private String name;

  /**
   * 父分类ID，用于构建分类树结构
   * 顶级分类的parentId为0
   */
  private long parentId;

  /**
   * 排序字段，用于控制分类的显示顺序
   */
  private long sort;

  /**
   * 是否显示
   * 0: 不显示
   * 1: 显示
   */
  private long isShow;

  /**
   * 创建时间
   */
  private java.sql.Timestamp createTime;

  /**
   * 更新时间
   */
  private java.sql.Timestamp updateTime;

  /**
   * 逻辑删除标记
   * 0: 未删除
   * 1: 已删除
   */
  @TableLogic
  private long isDeleted;
  
  /**
   * 子分类列表，用于构建树形结构
   * 不是数据库字段，只用于传输数据
   */
  @TableField(exist = false)
  private List<CourseCategory> children;
}
