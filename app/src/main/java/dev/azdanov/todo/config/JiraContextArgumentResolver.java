package dev.azdanov.todo.config;

import com.atlassian.connect.spring.AtlassianHostUser;
import com.nimbusds.jwt.JWTClaimsSet;
import dev.azdanov.todo.service.JiraContext;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class JiraContextArgumentResolver implements HandlerMethodArgumentResolver {

  private static final Logger log = LoggerFactory.getLogger(JiraContextArgumentResolver.class);

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter.getParameterType().equals(JiraContext.class);
  }

  @Override
  public Object resolveArgument(
      MethodParameter parameter,
      ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      WebDataBinderFactory binderFactory) {

    if (webRequest.getUserPrincipal() instanceof Authentication auth
        && auth.getPrincipal() instanceof AtlassianHostUser hostUser) {
      var clientKey = hostUser.getHost().getClientKey();
      var accountId =
          hostUser
              .getUserAccountId()
              .orElseThrow(() -> new IllegalStateException("User account ID is missing"));
      var issueId = 0L;
      if (auth.getCredentials() instanceof JWTClaimsSet claims) {
        issueId = extractJiraIssueId(claims);
      } else {
        log.warn(
            "Authentication credentials are not of type JWTClaimsSet for clientKey {} and accountId {}, they are of type {}",
            clientKey,
            accountId,
            auth.getCredentials() != null ? auth.getCredentials().getClass().getName() : "null");
      }

      return new JiraContext(clientKey, accountId, issueId);
    }

    throw new IllegalStateException("Current request is not authenticated via Atlassian Connect");
  }

  private Long extractJiraIssueId(JWTClaimsSet claims) {
    try {
      var context = claims.getJSONObjectClaim("context");
      if (context != null) {
        var jiraObj = context.get("jira");
        if (jiraObj instanceof Map<?, ?> jira && !jira.isEmpty()) {
          var issueObj = jira.get("issue");
          if (issueObj instanceof Map<?, ?> issue && !issue.isEmpty()) {
            var idObj = issue.get("id");
            if (idObj instanceof String idStr) {
              return Long.parseLong(idStr);
            } else if (idObj instanceof Number idNum) {
              return idNum.longValue();
            }
          }
        }
      }
    } catch (Exception e) {
      log.error("Failed to extract issue ID from JWT claims", e);
    }
    return 0L;
  }
}
