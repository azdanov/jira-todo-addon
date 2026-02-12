package dev.azdanov.todo.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.atlassian.connect.spring.AtlassianHost;
import com.atlassian.connect.spring.AtlassianHostUser;
import com.nimbusds.jwt.JWTClaimsSet;
import dev.azdanov.todo.service.JiraContext;
import java.text.ParseException;
import java.util.List;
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

  @Mock private Authentication authentication;
  @Mock private AtlassianHostUser hostUser;
  @Mock private AtlassianHost host;

  @BeforeEach
  void setUp() {
    resolver = new JiraContextArgumentResolver();
  }

  @Test
  void supportsParameter_parameterTypeIsJiraContext_returnTrue() {
    var parameter = mock(MethodParameter.class);
    doReturn(JiraContext.class).when(parameter).getParameterType();

    assertThat(resolver.supportsParameter(parameter)).isTrue();
  }

  @Test
  void resolveArgument_principalIsNotAuthenticated_throwException() {
    var parameter = mock(MethodParameter.class);
    var mavContainer = mock(ModelAndViewContainer.class);
    var webRequest = mock(NativeWebRequest.class);
    var binderFactory = mock(WebDataBinderFactory.class);

    when(webRequest.getUserPrincipal()).thenReturn(null);

    assertThatThrownBy(
            () -> resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Current request is not authenticated");
  }

  @Test
  void resolveFromAuthentication_principalIsNotAtlassianHostUser_throwException() {
    when(authentication.getPrincipal()).thenReturn(new Object());

    assertThatThrownBy(() -> resolver.resolveFromAuthentication(authentication))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Current request is not authenticated via Atlassian Connect");
  }

  @Test
  void resolveFromAuthentication_userAccountIdIsMissing_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.empty());

    assertThatThrownBy(() -> resolver.resolveFromAuthentication(authentication))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("User account ID is missing");
  }

  @Test
  void resolveFromAuthentication_credentialsAreNotJwt_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));
    when(authentication.getCredentials()).thenReturn("BasicAuthToken");

    assertThatThrownBy(() -> resolver.resolveFromAuthentication(authentication))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("JWT claims are missing in authentication credentials");
  }

  @Test
  void resolveFromAuthentication_jwtStructureIsMissing_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));

    Map<String, Object> issueMap = Map.of();
    Map<String, Object> jiraMap = Map.of("issue", issueMap);
    Map<String, Object> contextMap = Map.of("jira", jiraMap);
    JWTClaimsSet claims = new JWTClaimsSet.Builder().claim("context", contextMap).build();

    when(authentication.getCredentials()).thenReturn(claims);

    assertThatThrownBy(() -> resolver.resolveFromAuthentication(authentication))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Jira issue ID is missing in JWT claims");
  }

  @Test
  void resolveFromAuthentication_jwtStructureIsIncorrect_throwException() {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));

    List<Object> jiraList = List.of("[1,2,3]");
    Map<String, Object> contextMap = Map.of("jira", jiraList);
    JWTClaimsSet claims = new JWTClaimsSet.Builder().claim("context", contextMap).build();

    when(authentication.getCredentials()).thenReturn(claims);

    assertThatThrownBy(() -> resolver.resolveFromAuthentication(authentication))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Jira issue ID is missing in JWT claims");
  }

  @Test
  void resolveFromAuthentication_jwtHasValidClaims_returnValidContext() throws ParseException {
    setupAtlassianAuthentication();
    when(hostUser.getUserAccountId()).thenReturn(Optional.of("user-123"));
    when(host.getClientKey()).thenReturn("client-key-123");

    Map<String, Object> issueMap = Map.of("id", "10050");
    Map<String, Object> jiraMap = Map.of("issue", issueMap);
    Map<String, Object> contextMap = Map.of("jira", jiraMap);

    JWTClaimsSet claims = new JWTClaimsSet.Builder().claim("context", contextMap).build();

    when(authentication.getCredentials()).thenReturn(claims);

    JiraContext context = resolver.resolveFromAuthentication(authentication);

    assertThat(context.clientKey()).isEqualTo("client-key-123");
    assertThat(context.accountId()).isEqualTo("user-123");
    assertThat(context.issueId()).isEqualTo(10050L);
  }

  private void setupAtlassianAuthentication() {
    when(authentication.getPrincipal()).thenReturn(hostUser);
    when(hostUser.getHost()).thenReturn(host);
  }
}
