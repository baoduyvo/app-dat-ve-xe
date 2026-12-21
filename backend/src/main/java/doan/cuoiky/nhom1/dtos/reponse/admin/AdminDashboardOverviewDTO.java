package doan.cuoiky.nhom1.dtos.reponse.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminDashboardOverviewDTO {
  private Long totalUsers;
  private Long totalOperators;
  private Long totalRoutes;
  private Long totalTicketsSold;
}
