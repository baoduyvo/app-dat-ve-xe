package doan.cuoiky.nhom1.configs.swagger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

class ApiOrderCustomizerTest extends MockitoTestBase {
  @Mock RequestMappingHandlerMapping mapping;
  @InjectMocks ApiOrderCustomizer customizer;

  @Test
  void sortsPathsByAnnotation() throws Exception {
    var parser = new RequestMappingInfo.BuilderConfiguration();
    parser.setPatternParser(new org.springframework.web.util.pattern.PathPatternParser());
    var ant = new RequestMappingInfo.BuilderConfiguration();
    ant.setPathMatcher(new org.springframework.util.AntPathMatcher());
    Map<RequestMappingInfo, HandlerMethod> handlers = new LinkedHashMap<>();
    handlers.put(RequestMappingInfo.paths("/second").options(parser).build(), method("second"));
    handlers.put(RequestMappingInfo.paths("/first").options(ant).build(), method("first"));
    handlers.put(RequestMappingInfo.paths("/none").options(parser).build(), method("none"));
    when(mapping.getHandlerMethods()).thenReturn(handlers);
    OpenAPI api = new OpenAPI().paths(new Paths());
    for (String path : List.of("/none", "/second", "/first/")) {
      api.getPaths().addPathItem(path, new PathItem());
    }
    customizer.customise(api);
    assertThat(api.getPaths().keySet()).containsExactly("/first/", "/second", "/none");
  }

  @Test
  void apiWithoutPathsIsLeftAlone() {
    OpenAPI api = new OpenAPI();
    customizer.customise(api);
    assertThat(api.getPaths()).isNull();
  }

  private static HandlerMethod method(String name) throws Exception {
    return new HandlerMethod(new Api(), Api.class.getMethod(name));
  }

  static class Api {
    @ApiOrder(1)
    public void first() {}

    @ApiOrder(2)
    public void second() {}

    public void none() {}
  }
}
