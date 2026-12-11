# Companies House Payments Web Service
The Companies House Web Service for handling payments. This application is written using the [Spring Boot](https://spring.io/projects/spring-boot) 4 Java framework.

- Retrieves Payments data via the [SDK Manager](https://github.com/companieshouse/sdk-manager-java).
- Displays web screens required for payments.

### Requirements
In order to run this Web App locally you will need to install:

- [Java 21](https://www.oracle.com/java/technologies/downloads/#java21)
- [Maven](https://maven.apache.org/download.cgi)
- [Git](https://git-scm.com/downloads)
- [Payments API](https://github.com/companieshouse/payments.api.ch.gov.uk)

### Getting Started

1. [Configure your service](#configuration) if you want to override any of the defaults.
2. Enable a module in docker-chs-development that depends on payments-web, for example the orders module `chs-dev modules enable orders`
3. Enable development mode for the service `chs-dev development enable payments-web`. This builds the service from your local checkout using the `java` builder (Java 21).
4. Run your local docker environment `chs-dev up`
5. Check the status of the environment to make sure the service came up correctly `chs-dev status`


### Configuration

Key                | Description                                                                                                                                                                                                                                                                                                                                                                                                                                                   
-------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
`PAYMENTS_WEB_PORT`| The port of the Payments Web service                                                                                                                                                                                                                                                                                                                                                                                                                          
`HUMAN_LOG`        | For human readable logs                                                                                                                                                                                                                                                                                                                                                                                                                                       
`OTEL_LOG_ENABLED` | Set to `true` to export logs, traces and metrics via OpenTelemetry (default `false`)                                                                                                                                                                                                                                                                                                                                                                          
`OTEL_EXPORTER_OTLP_ENDPOINT`| Base URL of the OTLP collector; `/v1/logs`, `/v1/traces` and `/v1/metrics` are appended                                                                                                                                                                                                                                                                                                                                                                       
`FEATURE_FLAG_WELSH_LANG_ENABLED_031126`| `false` with its value set explicitly per environment in the `ECS service configuration` Temporary Welsh rollout flag, mapped to `welshLanguage.enabled`. When `true`, the language selector is shown on every journey that uses `payments.web.ch.gov.uk`. When `false` or unset, the selector is shown only to users whose shared session already holds a language, so journeys that already offer Welsh keep working and English-only journeys are unchanged. |

The page always follows the language held in the shared CHS session (`lang`), and `?lang=cy` or `?lang=en` changes it. The flag only controls where the selector is offered.

Flag removal is tracked in [COM-177](https://companieshouse.atlassian.net/browse/COM-177). When removing it, keep `welshLanguage.enabled=true` in `application.properties`: the shared `common-web-java` layout reads that property to show the selector.


### Web Pages

Page           | Address
---------------|-----------------------------
Payment Summary| `/payments/<payment_id>/pay`

### Building

```bash
mvn clean package
```

### Running the tests

```bash
mvn test
```

The container image used in ECS is built in the pipeline from `ecs-image-build/Dockerfile` using the packaged jar.

## Terraform ECS

### What does this code do?

The code present in this repository is used to define and deploy a dockerised container in AWS ECS.
This is done by calling a [module](https://github.com/companieshouse/terraform-modules/tree/main/aws/ecs) from terraform-modules. Application specific attributes are injected and the service is then deployed using Terraform via the CICD platform 'Concourse'.


Application specific attributes | Value                                | Description
:---------|:-----------------------------------------------------------------------------|:-----------
**ECS Cluster**        |payments-service                                     | ECS cluster (stack) the service belongs to
**Load balancer**      |{env}-chs-payments-web                                           | The load balancer that sits in front of the service
**Concourse pipeline**     |[Pipeline link](https://ci-platform.companieshouse.gov.uk/teams/team-development/pipelines/payments.web.ch.gov.uk) <br> [Pipeline code](https://github.com/companieshouse/ci-pipelines/blob/master/pipelines/ssplatform/team-development/payments.web.ch.gov.uk})                                  | Concourse pipeline link in shared services


### Contributing
- Please refer to the [ECS Development and Infrastructure Documentation](https://companieshouse.atlassian.net/wiki/spaces/DEVOPS/pages/4390649858/Copy+of+ECS+Development+and+Infrastructure+Documentation+Updated) for detailed information on the infrastructure being deployed.

### Testing
- Ensure the terraform runner local plan executes without issues. For information on terraform runners please see the [Terraform Runner Quickstart guide](https://companieshouse.atlassian.net/wiki/spaces/DEVOPS/pages/1694236886/Terraform+Runner+Quickstart).
- If you encounter any issues or have questions, reach out to the team on the **#platform** slack channel.

### Vault Configuration Updates
- Any secrets required for this service will be stored in Vault. For any updates to the Vault configuration, please consult with the **#platform** team and submit a workflow request.

### Useful Links
- [ECS service config dev repository](https://github.com/companieshouse/ecs-service-configs-dev)
- [ECS service config production repository](https://github.com/companieshouse/ecs-service-configs-production)
