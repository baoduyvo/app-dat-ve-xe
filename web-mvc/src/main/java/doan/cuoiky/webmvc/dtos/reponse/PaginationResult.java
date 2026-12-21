package doan.cuoiky.webmvc.dtos.reponse;

import java.util.List;

public class PaginationResult<T> {
    private PageableData pageableData;
    private List<T> data;

    public PaginationResult(PageableData pageableData, List<T> data) {
        this.pageableData = pageableData;
        this.data = data;
    }

    public PaginationResult() {
    }

    public static <T> PaginationResult<T> of(PageableData pageableData, List<T> data) {
        return new PaginationResult<>(pageableData, data);
    }

    public PageableData getPageableData() {
        return pageableData;
    }

    public void setPageableData(PageableData pageableData) {
        this.pageableData = pageableData;
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }
}
