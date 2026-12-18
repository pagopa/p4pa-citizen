package it.gov.pagopa.pu.citizen.connector.organization.config;

import it.gov.pagopa.pu.citizen.config.json.JsonConfig;
import it.gov.pagopa.pu.citizen.connector.BaseApiHolderTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Set;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationApisHolderTest extends BaseApiHolderTest {


  private OrganizationApisHolder apisHolder;
  private OrganizationApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = OrganizationApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new OrganizationApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getOrganizationSearchControllerApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
        .crudOrganizationsFindByBrokerIdAndFilters(1L, "orgName", "ipaCode", "orgFiscalCode", Set.of(),1, 1,  new ArrayList<>())
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
        .crudOrganizationsFindByBrokerIdAndFilters(1L, "orgName", "ipaCode", "orgFiscalCode", Set.of(),1, 1,  new ArrayList<>())
    );
  }

  @Test
  void whenGetOrganizationSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
        .crudOrganizationsFindByBrokerIdAndFilters(1L, "orgName", "ipaCode", "orgFiscalCode", Set.of(),1, 1,  new ArrayList<>()),
      apisHolder::unload);
  }

  @Test
  void whenGetOrganizationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrganizationEntityControllerApi(accessToken)
        .crudGetOrganization("1"),
      apisHolder::unload);
  }

  @Test
  void whenGetBrokerEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getBrokerEntityControllerApi(accessToken)
        .crudGetBroker("1"),
      apisHolder::unload);
  }

  @Test
  void whenGetBrokerSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getBrokerSearchControllerApi(accessToken)
        .crudBrokersFindBrokerByExternalId("externalId"),
      apisHolder::unload);
  }

  @Test
  void whenGetBrokerConfigurationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getBrokerConfigurationEntityControllerApi(accessToken)
        .crudGetBrokerconfiguration("1"),
      apisHolder::unload);
  }
}
