# Spring Core study notes

## Table of contents

- [Part 0 — PDF topic audit](#part-0--pdf-topic-audit)
- [Part 1 — Complete theory notes](#part-1--complete-theory-notes)
- [Part 2 — Practical implementations](#part-2--practical-implementations)
- [Part 3 — Annotation reference](#part-3--annotation-reference)
- [Part 4 — Revision and interviews](#part-4--revision-and-interviews)
- [Part 5 — Coverage checklist](#part-5--coverage-checklist)

## Part 0 — PDF topic audit

The page numbers below refer to PDF pages. Dates and notebook ruling are omitted.

| Pages | Content |
|---|---|
| 1–4 | Application frameworks, control flow, Spring family, modularity, capabilities and trade-offs |
| 5–8 | Direct construction of payment service, tight coupling, service locator, IoC, constructor injection, electronic-chip analogy |
| 9–10 | Container, bean definitions, spring-context dependency, component scanning, application context and lookup |
| 11–14 | Data holders and functionality holders, object graphs, configuration metadata, BeanFactory, ApplicationContext and bean registry |
| 15–18 | Managed versus manually created objects, constructor/setter/field injection, optional dependencies, reflection and circular references |
| 19–20 | Annotation, XML and Java configuration; @Configuration, @Bean, eager and lazy initialization |
| 21–22 | Singleton, prototype and web scopes |
| 23–25 | Type matching, name matching, qualifiers and primary candidates |
| 26–29 | @DependsOn, collection injection and @Order |
| 30–31 | Repeated introduction and topic map; bean lifecycle appears as a heading in the map |

**Scope.** The ecosystem diagram names other Spring projects only as context. The practical work uses standalone Spring Core container facilities. The source includes abbreviated code and incomplete method bodies. Exact identifiers in some handwritten examples are difficult to read, so the examples below retain their relationships using consistent names. A detailed lifecycle callback sequence is not present in the source and is identified as additional explanation.

## Part 1 — Complete theory notes

### 1. Application frameworks and Spring

**From My Notes.** An application framework helps developers build and run applications. It supplies reusable components and tools, handles common tasks, and encourages a consistent structure. The notes contrast a library call, where application code chooses when to call the library, with framework control, where the framework can call application code. The sketch shows your code entering Spring and Spring performing the requested work.

**Additional Explanation.** A framework usually offers extension points and conventions. You register classes or provide configuration, and the framework invokes them at appropriate times. For example, Spring creates a configured service and supplies its dependencies. Your code still controls ordinary method calls after obtaining the service. Libraries can also provide callbacks, so the distinction describes a common pattern rather than an absolute rule.

For each Spring rule, ask what problem it solves, what facility Spring offers, how it works, and how to use it. A component annotation identifies a class for discovery, provided scanning includes its package.

The family sketch includes Core, Boot, MVC, Data, Security, Integration, Cloud and Batch. These names represent related projects or modules with different purposes. MVC concerns web applications, Data helps with data access, Security addresses authentication and authorization, Integration connects systems, Cloud supports distributed application patterns, and Batch handles batch processing. Boot offers opinionated application setup and dependency starters. These are brief ecosystem references only.

**From My Notes.** Modularity lets a team select facilities it needs. The trade-off is responsibility for selecting and maintaining compatible dependencies. The notes list simplified configuration, dependency management, data access, transactions, integration, security, testing and support for building microservices with related projects.

**Technical Correction.** Spring Framework itself includes facilities such as JDBC support, transaction abstraction and testing support. Spring Security, Spring Data and Spring Cloud are separate projects. Authentication and authorization are distinct from dependency injection. Boot can simplify dependency selection, but the application can still customize dependencies.

### 2. Inversion of Control and the object graph

**From My Notes.** An OrderService originally constructs a PaymentService with new and calls its payment-processing method. The order object controls creation of the collaborator. Changing the payment implementation then requires changing the order class. Testing can be harder because the order object constructs the real collaborator.

```java
interface Payment { String label(); }
class DirectOrder {
    private final Payment payment = () -> "standard";
    String place() { return payment.label(); }
}
class InjectedOrder {
    private final Payment payment;
    InjectedOrder(Payment payment) { this.payment = payment; }
    String place() { return payment.label(); }
}
```

**Additional Explanation.** IoC means control over some operation is delegated to an external mechanism. In Spring, the container controls creation and assembly of managed objects. Dependency injection is one way to achieve IoC. The second class declares what it needs through its constructor. A caller or container supplies the dependency. A test can supply a lambda with a different label.

```mermaid
flowchart LR
  C[Configuration metadata] --> S[Spring container]
  S --> B[Create payment bean]
  B --> O[Create order bean with payment]
  O --> A[Application uses order]
```

The container reads definitions, resolves dependencies and creates the order after the required payment is available. Application code can then request the order and call its methods.

**From My Notes.** The service locator alternative asks a coordinator for a dependency. With injection, the class declares its requirement and receives the object. The electronic-chip analogy describes a component that knows what it needs and waits for another part to provide it. The analogy illustrates delegation, while actual Java objects still call their collaborators.

**Important points.** Injection reduces construction coupling. An interface can reduce coupling to a particular implementation, although Spring can also inject concrete types. IoC does not eliminate the need for object creation. Someone still supplies a construction recipe. Interview prompt: Can constructor injection be used without Spring? Yes. Passing an object to a constructor is ordinary Java.

### 3. Spring beans and the container

**From My Notes.** A Java application contains data holders such as AccountInfo and functionality holders such as AccountService. Data holders may have many instances. Services often have one shared instance and depend on other services. Together they form a network of objects. Configuration metadata acts as the blueprint describing which beans exist and how they are connected.

**Additional Explanation.** A bean is an object managed by the Spring container. A POJO is a plain Java object, which may or may not be a bean. A bean definition is a recipe containing information such as class or factory method, scope and dependency metadata. The registry stores definitions by name. A singleton cache stores instantiated singleton objects.

```mermaid
flowchart TD
  M[Configuration / annotations / XML] --> R[Bean definition registry]
  R --> F[Bean factory creates and wires objects]
  F --> I[Initialization callbacks]
  I --> U[Managed bean available]
```

**Important components.** BeanFactory is the basic lookup and creation interface. ApplicationContext extends BeanFactory and adds facilities such as events, resource loading and message resolution. AnnotationConfigApplicationContext accepts annotated configuration classes. ClassPathXmlApplicationContext loads XML from the classpath. DefaultListableBeanFactory is a common underlying implementation and also implements BeanDefinitionRegistry.

```java
try (var context = new AnnotationConfigApplicationContext(Config.class)) {
    String[] names = context.getBeanDefinitionNames();
    OrderService order = context.getBean(OrderService.class);
    order.place();
}
```

The names array contains definition names, including infrastructure definitions. To inspect a definition, obtain a BeanDefinition from a configurable context's bean factory with getBeanDefinition(name). getBeanDefinition is different from getBean, which returns an instance. A definition can be present before its object exists.

**Technical Correction.** A Spring singleton is one instance per bean definition per container, subject to normal factory behavior. Two definitions for the same class can produce two instances. new creates an ordinary object outside the container unless it is explicitly integrated. A context may create a singleton during startup or later if lazy.

### 4. Dependency injection variants

**From My Notes.** Constructor injection supplies dependencies through constructor arguments. Setter injection uses a setter method. Field injection places a dependency directly into a field marked with @Autowired. Benefits include easier substitution, testing and maintenance.

| Style | Example | Considerations |
|---|---|---|
| Constructor | OrderService(Payment payment) | Good for required dependencies; allows final fields |
| Setter | @Autowired void setPayment(Payment p) | Useful for optional or reconfigurable collaborators; object can exist before the setter runs |
| Field | @Autowired private Payment payment | Short syntax; hides requirements and makes plain unit construction awkward |

**Additional Explanation.** Spring selects a constructor, resolves arguments by type and creates the object. It then populates annotated fields and methods and runs initialization callbacks. With one constructor, @Autowired is unnecessary on Spring 4.3 and later. With multiple constructors, use an appropriate annotated constructor or a suitable default constructor according to Spring's constructor selection rules. Only one constructor can be annotated with required=true.

Spring can use reflection to assign private fields. Java module access restrictions can affect reflective access. Field injection is supported, but constructor injection usually makes dependencies clearer and enables immutability.

**Optional dependencies.** @Autowired(required=false) on a setter skips the call if its dependency cannot be resolved. The field remains at its existing value. This does not generally resolve ambiguity among multiple matching beans. Constructor injection can also express optionality with Optional<T> or a nullable parameter. For example, a constructor may accept Optional<ReceiptPrinter> and handle empty explicitly.

**Technical Correction.** Constructor injection can support optional dependencies. A constructor parameter is not guaranteed non-null merely because it is a constructor parameter. Validate mandatory values with Objects.requireNonNull when appropriate.

**Circular references.** If A requires B and B requires A through constructors, Spring cannot construct either first. Refactor responsibilities or introduce a separate coordinating service. Some setter cycles can be resolved by particular container settings using early references, but this has limitations and should not be a design goal.

### 5. Configuration and wiring

**From My Notes.** Three ways to describe dependencies are component annotations, XML configuration and Java configuration. The Java configuration class provides instructions to Spring. A @Bean method returns an object and can take other beans as arguments. This is useful when construction needs custom setup. The notes emphasize type safety and programmatic control.

```java
@Configuration
class PaymentConfig {
    @Bean
    Payment payment() { return () -> "standard"; }
    @Bean
    InjectedOrder order(Payment payment) { return new InjectedOrder(payment); }
}
```

Here Payment and InjectedOrder are the simple types shown earlier. Method parameters are resolved by the container. A @Bean method name is the default bean name. Full @Configuration classes normally intercept calls between non-static @Bean methods to preserve container semantics. Passing dependencies as parameters makes the relationship explicit.

@Component marks a class as a candidate for scanning. @ComponentScan specifies packages to scan, and @Configuration identifies a configuration class. @Service is a specialized component stereotype. Annotation-based configuration requires registering the configuration class or enabling scanning. XML can define the same relationships using bean and constructor-arg elements. See the runnable XML example in Part 2.

**Technical Correction.** XML remains supported. A class annotated @Component is not automatically discovered everywhere. A Java object returned from a @Bean method is managed even if its class has no component annotation.

### 6. Bean initialization and scopes

**From My Notes.** By default, singleton beans are eagerly initialized when the context starts. @Lazy can defer creation. If an eager bean requires a lazy bean directly, the lazy bean is created to satisfy that dependency. The notes describe eager initialization as potentially increasing startup time and lazy initialization as deferring work.

**Additional Explanation.** A typical managed bean is instantiated, has dependencies populated, passes through bean post-processors and initialization callbacks, and is made available. On context close, registered destruction callbacks run for managed singleton beans. @PostConstruct and @PreDestroy are common callbacks using the Jakarta annotations API in Spring 6. The InitializingBean and DisposableBean interfaces are alternatives. Prototype destruction is not automatically managed after handoff.

| Scope | Instance behavior |
|---|---|
| singleton | Default, shared per definition and container |
| prototype | New instance for each container request for that bean |
| request | One instance per HTTP request in a web-aware context |
| session | One instance per HTTP session in a web-aware context |
| application | One instance per ServletContext in a web-aware context |
| websocket | Associated with a WebSocket session in a suitable web context |

The web scopes are contextual examples from the diagram and discussion. They need a web-aware environment and are not demonstrated by the standalone console application. A session can contain many requests. Application scope follows the web application context rather than a single user.

```java
@Component
@Scope("prototype")
class Ticket {}
```

Two lookups of Ticket produce different objects. Injecting a prototype into a singleton normally resolves it once when that singleton is created. For repeated fresh instances, use an appropriate provider such as ObjectProvider<Ticket>.

### 7. Autowiring and candidate selection

**From My Notes.** Autowiring resolves a dependency using available beans. If several implementations satisfy an interface, Spring needs a way to choose. The notes show qualifiers, a matching variable name, and @Primary as solutions. A qualifier identifies a candidate at the injection point, and a primary bean supplies a default among candidates.

**Technical Correction.** An interface itself is a valid injection type when a matching implementation is registered. No matching candidate typically produces a NoSuchBeanDefinitionException, often wrapped in an UnsatisfiedDependencyException. Multiple unresolved candidates typically produce a NoUniqueBeanDefinitionException. @Autowired primarily resolves by type. Qualifiers narrow candidates, and a primary candidate can be preferred for a single-valued dependency. Name matching can serve as a fallback in eligible cases. In Spring 6.1 and later, Java parameter-name matching requires compilation with -parameters.

```java
@Bean @Primary
Payment standardPayment() { return () -> "standard"; }
@Bean
Payment expressPayment() { return () -> "express"; }
```

At a constructor parameter, @Qualifier("expressPayment") selects the matching candidate. A qualifier can also be placed on a bean declaration as a matching qualifier. Names alone can make wiring sensitive to refactoring. Prefer explicit qualifiers when a particular implementation is essential.

### 8. Creation order and collection order

**From My Notes.** A bean that needs another bean must have that dependency available. Independent beans do not have a reliable creation order for application logic. @DependsOn expresses an initialization dependency by name. A list can receive all beans of a type. @Order controls their relative position in an injected list.

```java
@Component @Order(10)
class CheckTask implements Task {
    public void run() { System.out.println("check"); }
}
@Component @DependsOn("checkTask") @Order(20)
class PackTask implements Task {
    public void run() { System.out.println("pack"); }
}
```

**Technical Correction.** @Order does not determine singleton startup order. @DependsOn establishes creation dependencies and, for singletons, corresponding destruction ordering. It does not assign list positions. Constructor dependencies already establish required creation relationships. Lower order values have higher priority in ordered collections. Without explicit ordering, do not rely on the order of matching components. Prototype beans can also participate in ordered collection injection. Creation order and the order of calling run() are separate matters.

## Part 2 — Practical implementations

The accompanying Maven project contains the complete source files. Use Java 17 or later and Maven. Spring Context 6.2.3 supplies the container and its transitive dependencies. Run `mvn compile exec:java` from the project directory.

| Example | Implementation and execution |
|---|---|
| IoC, DI, scanning and Java configuration | Config registers payment beans; OrderService receives the primary payment through its constructor. |
| Setter and field injection | SetterClient and FieldClient receive the primary payment after construction. |
| Selection and optional injection | QualifiedClient selects expressPayment; OptionalClient retains its default when no ReceiptPrinter exists. |
| Scope | Ticket is prototype; two lookups differ. Two OrderService lookups share an instance. |
| Ordering and collections | TaskRunner receives the ordered Task list. CheckTask runs before PackTask. DependsOn ensures CheckTask exists before TaskRunner. |
| XML wiring | beans.xml creates XmlPayment and passes it to OrderService in a separate context. |

The main method opens and closes each context using try-with-resources. The order service represents a backend operation, payment represents a replaceable collaborator, and tasks represent ordered processing steps.

Expected application lines are

```text
order: standard
setter: standard
field: standard
qualified: express
optional: no printer
singleton: true
prototype: false
check
pack
definitions: [context-dependent count]
xml: xml
```

The count includes Spring infrastructure definitions. The source files below form one project so each example can reuse the same configuration.

## Part 3 — Annotation reference

| Annotation | Target and purpose | Example | Important note |
|---|---|---|---|
| @Component | Class, scanning candidate | `@Component class Ticket {}` | Requires scanning or registration. |
| @Configuration | Class, bean configuration | `@Configuration class Config {}` | Register the class with the context. |
| @ComponentScan | Configuration class, package discovery | `@ComponentScan("study")` | Scans subpackages too. |
| @Bean | Method, object definition | `@Bean Payment payment() { return () -> "standard"; }` | Method name is the default bean name. |
| @Autowired | Constructor, field or method, injection | `@Autowired void setPayment(Payment p) {}` | Single constructors need no annotation. |
| @Qualifier | Parameter, field or method, narrow candidates | `@Qualifier("expressPayment") Payment p` | Must match an eligible candidate. |
| @Primary | Class or bean method, preferred candidate | `@Bean @Primary Payment payment() { return () -> "standard"; }` | Does not remove other beans. |
| @Scope | Class or bean method, scope selection | `@Scope("prototype")` | Prototype destruction is not automatic. |
| @Lazy | Class or bean method, defer initialization | `@Lazy @Component` | An eager dependent may trigger creation. |
| @DependsOn | Class or bean method, creation dependency | `@DependsOn("checkTask")` | Uses bean names. |
| @Order | Class or bean method, collection priority | `@Order(10)` | Lower values come first. |

### Additional reference

Spring 6 can recognize Jakarta @PostConstruct and @PreDestroy callbacks when the Jakarta annotations API is present. They mark initialization and destruction methods. These callbacks extend the lifecycle heading in the source.

## Part 4 — Revision and interviews

| Pair | Difference |
|---|---|
| IoC / DI | IoC delegates control. DI supplies collaborators. |
| BeanFactory / ApplicationContext | Basic bean access / extended application facilities. |
| Singleton / prototype | Shared per definition and container / new per lookup. |
| XML / Java / scanning | External definitions / factory methods / discovered component classes. |
| Constructor / setter / field | Arguments at construction / method after construction / reflective field population. |
| DependsOn / Order | Creation dependency / relative collection priority. |

**Beginner.** What is a bean? An object managed by Spring. Why inject a dependency? To separate construction from use and allow substitution.

**Intermediate.** Why can an interface be injected? Spring looks for an assignable implementation. What happens with two candidates? A qualifier or primary can resolve ambiguity, otherwise lookup may fail.

**Advanced.** Why does a lazy bean start early? An eager bean directly needs it. Does a prototype injected into a singleton refresh on each call? No, it is resolved at singleton creation. Why avoid constructor cycles? Neither object can be constructed first.

Common mistakes include assuming every annotated class is scanned, treating singleton as one per JVM, relying on @Order for startup, and assuming optional injection resolves ambiguity.

## Part 5 — Coverage checklist

| Source topic | Status |
|---|---|
| Framework and ecosystem overview | Completed |
| IoC, direct construction, locator and analogy | Completed |
| Container, registry, beans and lookup | Completed |
| Injection variants, optionality and cycles | Completed |
| Configuration styles and lazy initialization | Completed |
| Singleton, prototype and web scopes | Completed |
| Type, name, qualifier and primary selection | Completed |
| DependsOn, list injection and ordering | Completed |
| Lifecycle heading on final map | Completed |
| Abbreviated handwritten identifiers and unfinished code | Unclear in source |

## Complete project files

### pom.xml

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>study</groupId><artifactId>spring-core-study</artifactId><version>1.0</version>
  <properties><maven.compiler.release>17</maven.compiler.release><project.build.sourceEncoding>UTF-8</project.build.sourceEncoding></properties>
  <dependencies>
    <dependency><groupId>org.springframework</groupId><artifactId>spring-context</artifactId><version>6.2.3</version></dependency>
  </dependencies>
  <build><plugins>
    <plugin><groupId>org.apache.maven.plugins</groupId><artifactId>maven-compiler-plugin</artifactId><version>3.13.0</version><configuration><parameters>true</parameters></configuration></plugin>
    <plugin><groupId>org.codehaus.mojo</groupId><artifactId>exec-maven-plugin</artifactId><version>3.5.0</version><configuration><mainClass>study.Main</mainClass></configuration></plugin>
  </plugins></build>
</project>
```

### src/main/java/study/Main.java

```java
package study;

import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.beans.factory.annotation.*;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;

public class Main {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(Config.class)) {
            OrderService service = ctx.getBean(OrderService.class);
            service.place();
            System.out.println("setter: " + ctx.getBean(SetterClient.class).message());
            System.out.println("field: " + ctx.getBean(FieldClient.class).message());
            System.out.println("qualified: " + ctx.getBean(QualifiedClient.class).message());
            System.out.println("optional: " + ctx.getBean(OptionalClient.class).message());
            System.out.println("singleton: " + (service == ctx.getBean(OrderService.class)));
            System.out.println("prototype: " + (ctx.getBean(Ticket.class) == ctx.getBean(Ticket.class)));
            ctx.getBean(TaskRunner.class).run();
            System.out.println("definitions: " + ctx.getBeanDefinitionCount());
        }
        try (var xml = new ClassPathXmlApplicationContext("beans.xml")) {
            System.out.println("xml: " + xml.getBean(OrderService.class).description());
        }
    }
}

@Configuration
@ComponentScan(basePackageClasses = Main.class)
class Config {
    @Bean @Primary
    Payment standardPayment() { return () -> "standard"; }
    @Bean
    Payment expressPayment() { return () -> "express"; }
}

interface Payment { String label(); }

@Component
class OrderService {
    private final Payment payment;
    OrderService(Payment payment) { this.payment = payment; }
    String description() { return payment.label(); }
    void place() { System.out.println("order: " + description()); }
}

@Component
class SetterClient {
    private Payment payment;
    @Autowired void setPayment(Payment payment) { this.payment = payment; }
    String message() { return payment.label(); }
}

@Component
class FieldClient {
    @Autowired private Payment payment;
    String message() { return payment.label(); }
}

@Component
class QualifiedClient {
    private final Payment payment;
    QualifiedClient(@Qualifier("expressPayment") Payment payment) { this.payment = payment; }
    String message() { return payment.label(); }
}

interface ReceiptPrinter { void print(); }

@Component
class OptionalClient {
    private ReceiptPrinter printer;
    @Autowired(required = false)
    void setPrinter(ReceiptPrinter printer) { this.printer = printer; }
    String message() { return printer == null ? "no printer" : "printer available"; }
}

@Component @Scope("prototype")
class Ticket {}

interface Task { void run(); }

@Component @Order(20)
class PackTask implements Task {
    public void run() { System.out.println("pack"); }
}

@Component @Order(10)
class CheckTask implements Task {
    public void run() { System.out.println("check"); }
}

@Component
@DependsOn("checkTask")
class TaskRunner {
    private final List<Task> tasks;
    TaskRunner(List<Task> tasks) { this.tasks = tasks; }
    void run() { tasks.forEach(Task::run); }
}
```

### src/main/java/study/XmlPayment.java

```java
package study;

public class XmlPayment implements Payment {
    public String label() { return "xml"; }
}
```

### src/main/resources/beans.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd">
  <bean id="payment" class="study.XmlPayment"/>
  <bean id="orderService" class="study.OrderService">
    <constructor-arg ref="payment"/>
  </bean>
</beans>
```

