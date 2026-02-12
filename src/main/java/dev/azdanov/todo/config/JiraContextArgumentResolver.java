package dev.azdanov.todo.config;

import com.atlassian.connect.spring.AtlassianHostUser;
import com.nimbusds.jwt.JWTClaimsSet;
import dev.azdanov.todo.service.JiraContext;
import java.text.ParseException;
import java.util.Map;
import java.util.Optional;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class JiraContextArgumentResolver implements HandlerMethodArgumentResolver {

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter.getParameterType().equals(JiraContext.class);
  }

  @Override
  public Object resolveArgument(
      MethodParameter parameter,
      ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      WebDataBinderFactory binderFactory)
      throws ParseException {

    if (webRequest.getUserPrincipal() instanceof Authentication auth) {
      return resolveFromAuthentication(auth);
    }

    throw new IllegalStateException("Current request is not authenticated");
  }

  public JiraContext resolveFromAuthentication(Authentication auth) throws ParseException {
    if (!(auth.getPrincipal() instanceof AtlassianHostUser hostUser)) {
      throw new IllegalStateException("Current request is not authenticated via Atlassian Connect");
    }

    var clientKey = hostUser.getHost().getClientKey();
    var accountId =
        hostUser
            .getUserAccountId()
            .orElseThrow(() -> new IllegalStateException("User account ID is missing"));
    var issueId = extractJiraIssueId(auth);

    return new JiraContext(clientKey, accountId, issueId);
  }

  private Long extractJiraIssueId(Authentication auth) throws ParseException {
    var credentials = auth.getCredentials();
    if (!(credentials instanceof JWTClaimsSet claims)) {
      throw new IllegalStateException("JWT claims are missing in authentication credentials");
    }

    return Optional.ofNullable(claims.getJSONObjectClaim("context"))
        .map(context -> context.get("jira"))
        .filter(Map.class::isInstance)
        .map(Map.class::cast)
        .map(jira -> jira.get("issue"))
        .filter(Map.class::isInstance)
        .map(Map.class::cast)
        .map(issue -> issue.get("id"))
        .map(this::convertToLong)
        .orElseThrow(() -> new IllegalStateException("Jira issue ID is missing in JWT claims"));
  }

  private Long convertToLong(Object value) {
    if (value instanceof String str) {
      return Long.parseLong(str);
    } else if (value instanceof Number num) {
      return num.longValue();
    }
    return null;
  }
}
