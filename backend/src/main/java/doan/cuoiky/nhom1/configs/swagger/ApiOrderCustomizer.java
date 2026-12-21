package doan.cuoiky.nhom1.configs.swagger;

import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import java.util.*;
import java.util.stream.Collectors;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@Component
public class ApiOrderCustomizer implements OpenApiCustomizer {

  private final RequestMappingHandlerMapping handlerMapping;

  public ApiOrderCustomizer(
      @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
    this.handlerMapping = handlerMapping;
  }

  @Override
  public void customise(OpenAPI openApi) {
    Map<String, PathItem> original = openApi.getPaths();
    if (original == null) return;

    Map<String, Integer> orderMap = new HashMap<>();

    /* Get all handler methods from Spring */
    handlerMapping
        .getHandlerMethods()
        .forEach(
            (info, method) -> {
              ApiOrder apiOrder = method.getMethodAnnotation(ApiOrder.class);
              if (apiOrder != null) {
                List<String> paths;
                if (info.getPatternsCondition() != null) {
                  paths = new ArrayList<>(info.getPatternsCondition().getPatterns());
                } else if (info.getPathPatternsCondition() != null) {
                  paths = info.getPathPatternsCondition().getPatternValues().stream().toList();
                } else {
                  paths = List.of();
                }

                paths.forEach(
                    pattern -> {
                      String normalized = normalize(pattern);
                      orderMap.put(normalized, apiOrder.value());
                    });
              }
            });

    /* Sort by ApiOrder value */
    Map<String, PathItem> sorted =
        original.entrySet().stream()
            .sorted(
                Comparator.comparingInt(
                    e -> orderMap.getOrDefault(normalize(e.getKey()), Integer.MAX_VALUE)))
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

    openApi.setPaths(new io.swagger.v3.oas.models.Paths());
    sorted.forEach(openApi.getPaths()::addPathItem);
  }

  private String normalize(String path) {
    return path.replaceAll("/$", "");
  }
}
