package dev.azdanov.todo.config;

import com.atlassian.connect.spring.AtlassianHostUser;
import com.nimbusds.jwt.JWTClaimsSet;
import dev.azdanov.todo.service.JiraContext;
import java.text.ParseException;
import java.util.Map;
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

    if (webRequest.getUserPrincipal() instanceof Authentication auth
        && auth.getPrincipal() instanceof AtlassianHostUser hostUser) {
      var clientKey = hostUser.getHost().getClientKey();
      var accountId =
          hostUser
              .getUserAccountId()
              .orElseThrow(() -> new IllegalStateException("User account ID is missing"));
      var issueId = extractJiraIssueId(auth);

      return new JiraContext(clientKey, accountId, issueId);
    }

    throw new IllegalStateException("Current request is not authenticated via Atlassian Connect");
  }

  private Long extractJiraIssueId(Authentication auth) throws ParseException {
    var credentials = auth.getCredentials();
    if (!(credentials instanceof JWTClaimsSet claims)) {
      throw new IllegalStateException("JWT claims are missing in authentication credentials");
    }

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

    throw new IllegalStateException("Jira issue ID is missing in JWT claims");
  }
}
