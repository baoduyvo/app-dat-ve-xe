package doan.cuoiky.nhom1.dtos.reponse.pagination;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeaderPaginationResult<H, T> {

  private H context;
  private PaginationResult<T> data;

  public static <H, T> HeaderPaginationResult<H, T> of(
      H context, PageableData pageableData, List<T> data) {
    return new HeaderPaginationResult<>(context, PaginationResult.of(pageableData, data));
  }
}
