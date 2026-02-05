# Todo App Jira Addon

A personal todo checklist Jira addon built with Spring Boot and React.

Code follows the Google Java and Prettier style guides. Eslint is configured for the React and TypeScript code.

## Getting Started

To run the Spring Boot application:

```bash
./mvnw spring-boot:run
```

You can develop the UI without the backend running, thanks to MSW mocks:

```bash
cd src/ui
npm install
npm run dev
```

## Building and Running for Production

To bundle the UI and Backend into a single JAR file. It will build the React app, copy the assets to the Spring Boot
resources. Thymeleaf is used to be able to inject the required components for the iframe to function properly.

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

## Useful links

- https://developer.atlassian.com/cloud/jira/platform/getting-started-with-connect/#before-you-begin
- https://bitbucket.org/atlassian/atlassian-connect-spring-boot/src/master/
- https://atlassian.design/get-started/develop/atlassians
- https://developer.atlassian.com/cloud/jira/platform/about-the-connect-javascript-api/
- https://developer.atlassian.com/cloud/jira/platform/understanding-jwt-for-connect-apps/


- https://vite.dev/config/
- https://mswjs.io/docs
- https://github.com/wimdeblauwe/error-handling-spring-boot-starter
- https://github.com/wimdeblauwe/vite-spring-boot
- https://zod.dev/
- https://tanstack.com/query/v4
