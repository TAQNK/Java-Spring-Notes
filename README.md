# Java Spring Notes

A study collection for Spring Framework fundamentals, with a focus on Spring Core. Use the handwritten notes as the source, the digital notes for study, and the Maven example for practice.

## Master index

### 1. Spring Framework fundamentals
- Application frameworks and libraries
- Spring Framework and the Spring family
- Modularity, benefits and trade-offs
- Overview of Spring capabilities

### 2. Inversion of Control
- Traditional object creation and tight coupling
- Service locator pattern
- IoC and dependency injection
- Object graphs and application components

### 3. Spring container and beans
- Bean definitions and bean registry
- BeanFactory and ApplicationContext
- Creating and retrieving beans
- Managed and manually created objects
- Bean initialization and lifecycle

### 4. Dependency injection
- Constructor injection
- Setter injection
- Field injection
- Optional dependencies
- Circular dependencies

### 5. Bean configuration
- Component scanning and annotations
- Java configuration with @Configuration and @Bean
- XML configuration
- Eager and lazy initialization

### 6. Bean scopes
- Singleton
- Prototype
- Request and session
- Application and WebSocket scope

### 7. Autowiring and bean selection
- Matching by type and name
- @Autowired
- @Qualifier
- @Primary
- Injecting collections of beans

### 8. Initialization and ordering
- Dependency-driven creation
- @DependsOn
- @Order and collection ordering
- Creation order versus execution order

### 9. Revision
- Core annotation reference
- Comparison tables
- Interview questions
- Common mistakes

## Study materials

| Resource | Use |
|---|---|
| [Handwritten fundamentals notes](Spring%20Fundamentals/hanwritten-notes.pdf) | Original handwritten material |
| [Digital study notes](Spring%20Fundamentals/spring-core-example/Study%20Notes.md) | Theory, examples, reference and revision |
| [Maven project](Spring%20Fundamentals/spring-core-example/pom.xml) | Runnable Spring Core examples |
| [Annotation reference](spring-master-annotations.pdf) | Supplementary annotation material |
| [All-in-one notes](spring-all-in-one.pdf) | Additional handwritten study material |

## Run the examples

Install Java 17 or later and Maven. From PowerShell, starting in this folder, run

```powershell
Set-Location "Spring Fundamentals/spring-core-example"
mvn compile exec:java
```

The program demonstrates constructor, setter and field injection, bean selection, scopes, ordered tasks and XML configuration. Maven may need internet access to download dependencies on the first run.

## Suggested study order

1. Read sections 1–3 to understand the container and object graph.
2. Study injection and configuration in sections 4–5.
3. Run the example and compare the output with the source code.
4. Review scopes, selection and ordering in sections 6–8.
5. Use section 9 for revision and interview preparation.

The examples use standalone Spring Framework. Other Spring projects appear only as ecosystem context.
