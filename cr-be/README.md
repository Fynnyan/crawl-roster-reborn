# Crawl-Roster Backend

Spring Boot backend with the REST API and discord integration. 

## Setup

### Configuration

The following environment variables must be set to start the backend:

- `DISCORD_CLIENT_ID`
- `DISCORD_CLIENT_SECRET`
- `DISCORD_CLIENT_REDIRECT_URI` - format `{base-url}/login/oauth2/code/discord`

For local dev create the `generated/secrets/secrets.properties` file with: 
```
spring.security.oauth2.client.registration.discord.client-id=
spring.security.oauth2.client.registration.discord.client-secret=
spring.security.oauth2.client.registration.discord.redirect-uri=http://localhost:8080/login/oauth2/code/discord
roster.discord.bot.token=
```

### Build and Run

Use `./gradlew build` to build the project.

The following tasks are part of the execution chain:
* `cr-api:build-api` - bundle and copy the open api spec file into the backend. 
* `flywayMigrate` - create h2db and flyway migrate
* `jooqCodegen` - generate jooq code
* `openApiGenerate` - generate api models and controllers and service interfaces

## Spring 

### Spring Profiles

Spring profiles are used to enable/disable certain features of the backend.
Besides that, for deployments the profile will contain env name.  

* `default` - the default profile, used for local development
* `test` - profile for testing, used for local and ci testing 
* `prod` - production