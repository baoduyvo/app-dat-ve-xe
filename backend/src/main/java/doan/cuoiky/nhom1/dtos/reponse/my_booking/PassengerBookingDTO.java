package doan.cuoiky.nhom1.dtos.reponse.my_booking;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassengerBookingDTO {

  private String name;
  private String phone;
  private String email;
}
