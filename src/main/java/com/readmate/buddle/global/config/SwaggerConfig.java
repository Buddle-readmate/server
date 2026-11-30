package com.readmate.buddle.global.config;

import static io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP;

import com.readmate.buddle.global.security.resolver.LoginUser;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

  private static final String BEARER_SCHEME = "bearerAuth";
  private static final String API_TITLE = "Buddle API";
  private static final String API_DESCRIPTION = "Buddle API 명세서";
  private static final String API_VERSION = "v1.0.0";

  static {
    SpringDocUtils config = SpringDocUtils.getConfig();
    config.addAnnotationsToIgnore(LoginUser.class);
  }

  @Bean
  public OpenAPI openApi() {
    Components components = new Components().addSecuritySchemes(BEARER_SCHEME, bearerScheme());
    SecurityRequirement requirement = new SecurityRequirement().addList(BEARER_SCHEME);
    return new OpenAPI().info(apiInfo()).components(components).addSecurityItem(requirement);
  }

  private static Info apiInfo() {
    return new Info().title(API_TITLE).description(API_DESCRIPTION).version(API_VERSION);
  }

  private static SecurityScheme bearerScheme() {
    return new SecurityScheme().type(HTTP).scheme("bearer").bearerFormat("JWT");
  }
}
