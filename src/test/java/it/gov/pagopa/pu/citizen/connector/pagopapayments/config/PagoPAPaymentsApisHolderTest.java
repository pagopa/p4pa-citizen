package it.gov.pagopa.pu.citizen.connector.pagopapayments.config;

import it.gov.pagopa.pu.citizen.config.json.JsonConfig;
import it.gov.pagopa.pu.citizen.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoPAPaymentsApisHolderTest extends BaseApiHolderTest {
  @Mock
  private RestTemplateBuilder restTemplateBuilderMock;

  private PagoPAPaymentsApisHolder apisHolder;
  private PagoPAPaymentsApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = PagoPAPaymentsApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new PagoPAPaymentsApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getPrintPaymentNoticeControllerApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getPrintPaymentNoticeControllerApi(accessToken)
        .generateNotice("iuv",new DebtPositionDTO())
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getPrintPaymentNoticeControllerApi(accessToken)
        .generateNotice("iuv",new DebtPositionDTO())
    );
  }

  @Test
  void whenGetPrintPaymentNoticeControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getPrintPaymentNoticeControllerApi(accessToken)
        .generateNotice("iuv",new DebtPositionDTO()),
      apisHolder::unload
    );
  }
}

