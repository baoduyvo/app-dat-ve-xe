package doan.cuoiky.nhom1.shared.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import doan.cuoiky.nhom1.shared.util.EmailUtils;
import java.io.IOException;

/** Chuẩn hóa email khi đọc request, trước bước validate */
public class EmailDeserializer extends StdScalarDeserializer<String> {

  public EmailDeserializer() {
    super(String.class);
  }

  @Override
  public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
    return EmailUtils.normalize(_parseString(parser, context, this));
  }
}
