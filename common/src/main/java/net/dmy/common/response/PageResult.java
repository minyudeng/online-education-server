package net.dmy.common.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果封装类
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页结果")
public class PageResult<T> {

    /**
     * 总记录数
     */
    @Schema(description = "总记录数")
    private long total;

    /**
     * 当前页数据
     */
    @Schema(description = "当前页数据")
    private List<T> list;

    /**
     * 创建分页结果
     *
     * @param list  列表数据
     * @param total 总记录数
     * @param <T>   数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(List<T> list, long total) {
        return PageResult.<T>builder()
                .list(list)
                .total(total)
                .build();
    }
}