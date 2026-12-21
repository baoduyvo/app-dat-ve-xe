package doan.cuoiky.webmvc.dtos.reponse;

import java.util.List;

public class HeaderPaginationResult<H, T> {

    private H context;
    private PaginationResult<T> data;

    public HeaderPaginationResult(H context, PaginationResult<T> of) {
    }

    public static <H, T> HeaderPaginationResult<H, T> of(
            H context, PageableData pageableData, List<T> data) {
        return new HeaderPaginationResult<>(context, PaginationResult.of(pageableData, data));
    }

    public H getContext() {
        return context;
    }

    public void setContext(H context) {
        this.context = context;
    }

    public PaginationResult<T> getData() {
        return data;
    }

    public void setData(PaginationResult<T> data) {
        this.data = data;
    }
}
