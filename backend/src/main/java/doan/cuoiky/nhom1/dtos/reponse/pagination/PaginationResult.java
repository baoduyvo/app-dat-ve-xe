package doan.cuoiky.nhom1.dtos.reponse.pagination;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginationResult<T> {
  private PageableData pageableData;
  private List<T> data;

  public PaginationResult(PageableData pageableData, List<T> data) {
    this.pageableData = pageableData;
    this.data = data;
  }

  public PaginationResult() {}

  public static <T> PaginationResult<T> of(PageableData pageableData, List<T> data) {
    return new PaginationResult<>(pageableData, data);
  }
}
