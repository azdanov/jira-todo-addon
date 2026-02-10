package dev.azdanov.todo.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.atlassian.connect.spring.AtlassianHost;
import com.atlassian.connect.spring.AtlassianHostUser;
import com.nimbusds.jwt.JWTClaimsSet;
import dev.azdanov.todo.service.JiraContext;
import java.text.ParseException;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.ModelAndViewContainer;

@ExtendWith(MockitoExtension.class)
class JiraContextArgumentResolverTest {

  private JiraContextArgumentResolver resolver;

  @Mock private MethodParameter parameter;
  @Mock private ModelAndViewContainer mavContainer;
  @Mock private NativeWebRequest webRequest;
  @Mock private WebDataBinderFactory binderFactory;
  @Mock private Authentication authentication;
  @Mock private AtlassianHostUser hostUser;
  @Mock private AtlassianHost host;

  @BeforeEach
  void setUp() {
    resolver = new JiraContextArgumentResolver();
  }

  @Test
  void resolveArgument_principalIsNotAuthenticated_throwException() {
    when(webRequest.getUserPrincipal()).thenReturn(null);

    assertThatThrownBy(
            () -> resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Current request is not authenticated via Atlassian Connect");
  }

  @Test
  void resolveArgument_principalIsNotAtlassianHostUser_throwException() {
    when(webRequest.getUserPrincipal()).thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn(new Object());

    assertThatThrownBy(
            () -> resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Current request is not authenticated via Atlassian Connect");
  }

  @Test
  void resolveArgument_userAccountIdIsMissing_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.empty());

    assertThatThrownBy(
            () -> resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("User account ID is missing");
  }

  @Test
  void resolveArgument_credentialsAreNotJwt_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));
    when(authentication.getCredentials()).thenReturn("BasicAuthToken");

    assertThatThrownBy(
            () -> resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("JWT claims are missing in authentication credentials");
  }

  @Test
  void resolveArgument_jwtStructureIsMissing_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));

    Map<String, Object> issueMap = Map.of();
    Map<String, Object> jiraMap = Map.of("issue", issueMap);
    Map<String, Object> contextMap = Map.of("jira", jiraMap);
    JWTClaimsSet claims = new JWTClaimsSet.Builder().claim("context", contextMap).build();

    when(authentication.getCredentials()).thenReturn(claims);

    assertThatThrownBy(
            () -> resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Jira issue ID is missing in JWT claims");
  }

  @Test
  void resolveArgument_jwtHasValidIssueContext_returnValidContext() throws ParseException {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));

    Map<String, Object> issueMap = Map.of("id", "10050");
    Map<String, Object> jiraMap = Map.of("issue", issueMap);
    Map<String, Object> contextMap = Map.of("jira", jiraMap);

    JWTClaimsSet claims = new JWTClaimsSet.Builder().claim("context", contextMap).build();

    when(authentication.getCredentials()).thenReturn(claims);

    Object result = resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory);

    assertThat(result).isInstanceOf(JiraContext.class);
    JiraContext context = (JiraContext) result;
    assertThat(context.clientKey()).isEqualTo("client-key-123");
    assertThat(context.accountId()).isEqualTo("user-123");
    assertThat(context.issueId()).isEqualTo(10050L);
  }

  private void setupAtlassianAuthentication() {
    when(webRequest.getUserPrincipal()).thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn(hostUser);
    when(hostUser.getHost()).thenReturn(host);
    when(host.getClientKey()).thenReturn("client-key-123");
  }
}
