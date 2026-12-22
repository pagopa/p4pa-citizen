package it.gov.pagopa.pu.citizen.connector.organization.config;


import it.gov.pagopa.pu.citizen.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.pu.citizen.connector.organization.mapper.OrganizationErrorDTOMapper;
import it.gov.pagopa.pu.organization.generated.ApiClient;
import it.gov.pagopa.pu.organization.client.generated.*;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationErrorDTO;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OrganizationApisHolder {
  private final OrganizationSearchControllerApi organizationSearchControllerApi;
  private final OrganizationEntityControllerApi organizationEntityControllerApi;
  private final BrokerEntityControllerApi brokerEntityControllerApi;
  private final BrokerSearchControllerApi brokerSearchControllerApi;
  private final BrokerConfigurationEntityControllerApi brokerConfigurationEntityControllerApi;
  private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

  public OrganizationApisHolder(
    OrganizationApiClientConfig clientConfig,
    RestClient.Builder restClientBuilder,
    JsonMapper jsonMapper
  ){
    RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
      new HttpClientErrorJsonBodyHandler<>(jsonMapper, "ORGANIZATION", OrganizationErrorDTO.class, OrganizationErrorDTOMapper::map));
    ApiClient apiClient = new ApiClient(restClient);
    apiClient.setBasePath(clientConfig.getBaseUrl());
    apiClient.setBearerToken(bearerTokenHolder::get);

    this.organizationSearchControllerApi = new OrganizationSearchControllerApi(apiClient);
    this.organizationEntityControllerApi = new OrganizationEntityControllerApi(apiClient);
    this.brokerEntityControllerApi = new BrokerEntityControllerApi(apiClient);
    this.brokerSearchControllerApi = new BrokerSearchControllerApi(apiClient);
    this.brokerConfigurationEntityControllerApi = new BrokerConfigurationEntityControllerApi(apiClient);
  }

  @PreDestroy
  public void unload(){
    bearerTokenHolder.remove();
  }

  /** It will return a {@link OrganizationSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
  public OrganizationSearchControllerApi getOrganizationSearchControllerApi(String accessToken){
    return getApi(accessToken, organizationSearchControllerApi);
  }

  /** It will return a {@link OrganizationEntityControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
  public OrganizationEntityControllerApi getOrganizationEntityControllerApi(String accessToken){
    return getApi(accessToken,organizationEntityControllerApi);
  }

  /** It will return a {@link BrokerEntityControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
  public BrokerEntityControllerApi getBrokerEntityControllerApi(String accessToken){
    return getApi(accessToken,brokerEntityControllerApi);
  }

  /** It will return a {@link BrokerSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
  public BrokerSearchControllerApi getBrokerSearchControllerApi(String accessToken){
    return getApi(accessToken, brokerSearchControllerApi);
  }

  /** It will return a {@link BrokerConfigurationEntityControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
  public BrokerConfigurationEntityControllerApi getBrokerConfigurationEntityControllerApi(String accessToken){
    return getApi(accessToken, brokerConfigurationEntityControllerApi);
  }

  private <T> T getApi(String accessToken, T api) {
    bearerTokenHolder.set(accessToken);
    return api;
  }

}
