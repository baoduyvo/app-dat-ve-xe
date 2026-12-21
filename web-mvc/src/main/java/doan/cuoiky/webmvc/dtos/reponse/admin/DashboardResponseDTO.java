package doan.cuoiky.webmvc.dtos.reponse.admin;

public class DashboardResponseDTO {
    private Integer totalUsers;
    private Integer totalOperators;
    private Integer totalRoutes;
    private Integer totalTicketsSold;

    public Integer getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Integer totalUsers) { this.totalUsers = totalUsers; }

    public Integer getTotalOperators() { return totalOperators; }
    public void setTotalOperators(Integer totalOperators) { this.totalOperators = totalOperators; }

    public Integer getTotalRoutes() { return totalRoutes; }
    public void setTotalRoutes(Integer totalRoutes) { this.totalRoutes = totalRoutes; }

    public Integer getTotalTicketsSold() { return totalTicketsSold; }
    public void setTotalTicketsSold(Integer totalTicketsSold) { this.totalTicketsSold = totalTicketsSold; }
}
