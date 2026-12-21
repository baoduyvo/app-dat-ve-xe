package doan.cuoiky.nhom1.dtos.reponse;

import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class MessageCode implements Serializable {

  protected int code;
  protected String message;

  public MessageCode(int code, String message) {
    this.code = code;
    this.message = message;
  }

  public MessageCode(HttpStatus status) {

    this.code = status.value();
    this.message = status.getReasonPhrase();
  }
}
