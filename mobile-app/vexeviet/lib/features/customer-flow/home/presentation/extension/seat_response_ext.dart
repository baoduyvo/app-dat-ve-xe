import 'package:vexeviet/features/customer-flow/home/domain/enum/seat_instances_status.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/seat_response.dart';

extension SeatUiStatus on SeatResponse {
  bool get isHeldByOther => status == SeatInstancesStatus.held && !heldByMe;

  bool get isHeldByMe => status == SeatInstancesStatus.held && heldByMe;

  SeatResponse? findBySeatNumber(String seatNumber) {
    return seatNumber == seatNumber ? this : null;
  }
}
