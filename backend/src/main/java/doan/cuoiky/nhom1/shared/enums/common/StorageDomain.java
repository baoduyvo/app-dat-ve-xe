package doan.cuoiky.nhom1.shared.enums.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StorageDomain {
  USER("users"),
  TICKET("ticket");

  private final String domainName;
}
