package doan.cuoiky.webmvc.dtos.reponse;

public class PageableData {
    private int pageNumber;
    private int pageSize;
    private int totalPage;
    private long totalRecord;

    public int getPageNumber() { return pageNumber; }
    public void setPageNumber(int pageNumber) { this.pageNumber = pageNumber; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public int getTotalPage() { return totalPage; }
    public void setTotalPage(int totalPage) { this.totalPage = totalPage; }

    public long getTotalRecord() { return totalRecord; }
    public void setTotalRecord(long totalRecord) { this.totalRecord = totalRecord; }
}
