package doan.cuoiky.webmvc.dtos.reponse;

public class BaseResponse<T> {
    private String timestamp;
    private Integer status;
    private String message;
    private T data;

    private PageableData pagination;

    public PageableData getPagination() {
        return pagination;
    }

    public BaseResponse(String timestamp, Integer status, String message, T data, PageableData pagination) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
        this.data = data;
        this.pagination = pagination;
    }

    public void setPagination(PageableData pagination) {
        this.pagination = pagination;
    }

    public BaseResponse() {
        this.timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public BaseResponse(String timestamp, Integer status, String message, T data) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}