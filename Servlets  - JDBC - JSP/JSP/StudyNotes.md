# JSP Study Notes

JavaServer Pages, now called **Jakarta Server Pages (JSP)**, is a server-side view technology for generating responses such as HTML. These notes follow the four handwritten pages and add explanations, runnable examples and interview revision.

## Table of contents

- [Part 0 — Source audit](#part-0--source-audit)
- [Part 1 — Theory](#part-1--theory)
- [Part 2 — Practical examples](#part-2--practical-examples)
- [Part 3 — Syntax reference](#part-3--syntax-reference)
- [Part 4 — Revision and interviews](#part-4--revision-and-interviews)
- [Part 5 — Coverage checklist](#part-5--coverage-checklist)

## Part 0 — Source audit

| PDF page | Topics |
|---|---|
| 1 | JSP definition, server and browser output, advantages, servlet versus JSP, MVC, translation and execution flow |
| 2 | Reuse of compiled JSP, lifecycle, scriptlets and expressions |
| 3 | Declarations, class members, directives, page attributes |
| 4 | Include and taglib directives, JSTL, standard actions and JSP comments |

The handwritten example names and some text at the right edge are difficult to read. The visible relationships and syntax are retained with consistent example names. No missing text has been treated as an exact transcription.

Throughout the guide, **From My Notes** identifies ideas from the PDF, **Additional Explanation** adds background, and **Technical Correction** clarifies an inaccurate or incomplete statement.

## Part 1 — Theory

### 1. What is JSP?

**From My Notes.** A JSP page is an HTML-oriented page processed on the server. It can contain Java expressions and other JSP elements. The browser receives the generated HTML. The notes illustrate a Java variable named `user` and an HTML heading that displays its value.

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<html>
<body>
    <% String user = "Tau"; %>
    <h1>Hi <%= user %></h1>
</body>
</html>
```

The response contains an HTML heading such as `<h1>Hi Tau</h1>`. The JSP source and Java statement run on the server and are not sent to the browser as source.

**Additional Explanation.** A JSP container translates the page into servlet source and compiles it into a class. It then manages the servlet instance and invokes it for requests. JSP can also use Expression Language (EL) and tag libraries to display data supplied by Java code.

### 2. Why use JSP?

**From My Notes.** Writing an entire HTML page using Java output statements in a servlet is cumbersome. JSP lets developers write HTML directly and insert dynamic values. The notes list separation of business and presentation logic, embedding Java in HTML, readability, portability, MVC, JavaBean reuse and JSTL.

**Additional Explanation.** JSP is useful for server-rendered pages where a controller prepares data and a view formats it. For example, an order controller can obtain an order list and place it in a request attribute. The JSP renders that list.

| Benefit | Meaning |
|---|---|
| Separation of concerns | Java services handle business operations while JSP focuses on presentation. |
| Readability | HTML structure remains visible in the view. |
| Reuse | Shared fragments, JavaBeans and tag libraries can reduce duplication. |
| Portability | A JSP can run in a compatible Java web container. |
| MVC support | JSP commonly serves as the View in Model–View–Controller. |
| JSTL | Standard tags support conditions, iteration and other view tasks. |

**Technical Correction.** Embedding Java is supported, but large scriptlets make views harder to maintain. A JSP is portable only when the container supports the required specifications and dependencies.

### 3. Servlet versus JSP

**From My Notes.** A servlet is primarily Java code and is commonly used for request processing. A JSP is primarily HTML and is suitable for presentation. The notes associate servlets with controllers and JSP with views.

| Aspect | Servlet | JSP |
|---|---|---|
| Main form | Java class | HTML-oriented template |
| Common role | Controller and request processing | View and response rendering |
| HTML generation | Java writer calls when rendering directly | Write HTML in the page |
| Data | Can prepare request attributes | Can read attributes using EL |
| Runtime | Container invokes servlet methods | Container translates JSP into a servlet |

**Technical Correction.** A servlet can render HTML, and a JSP ultimately runs as a servlet. Business logic is usually placed in service classes. JSP tag libraries are especially useful in views, while a servlet does not need a JSP tag library for ordinary Java processing.

### 4. JSP architecture and request flow

**From My Notes.** The diagram starts with a client request such as `GET /welcome.jsp`. The web container and JSP engine translate the page to servlet source, compile it, execute the servlet and send the response to the browser.

```mermaid
flowchart TD
    A[Browser sends GET request] --> B[Web container routes request]
    B --> C{Compiled JSP available and current?}
    C -- No --> D[Translate JSP to servlet source]
    D --> E[Compile servlet class]
    E --> F[Load and initialize servlet]
    C -- Yes --> G[Execute _jspService]
    F --> G
    G --> H[Send generated response]
    H --> I[Browser renders HTML]
```

The translation and compilation steps generally happen on first use or after a change is detected. A container may also precompile pages during deployment. The generated class can be reused for later requests.

**Technical Correction.** The browser does not execute JSP or Java. Compilation is normally reused while the generated page is current. The exact change-detection and recompilation behavior depends on container configuration.

### 5. JSP lifecycle

**From My Notes.** A JSP follows a servlet lifecycle because it is converted into a servlet. The three named stages are initialization, request processing and destruction.

| Method | When it runs | Purpose |
|---|---|---|
| `jspInit()` | Once for each initialized JSP servlet instance | Initialize page-level resources |
| `_jspService(request, response)` | For each request handled by the page | Evaluate the page and produce the response |
| `jspDestroy()` | When the initialized instance is removed from service | Release resources owned by the instance |

**Additional Explanation.** The container generates `_jspService`. JSP authors may define `jspInit` and `jspDestroy` in a declaration when needed. Avoid overriding `_jspService`. Multiple requests may use the same instance concurrently, so mutable instance fields can produce incorrect results.

```jsp
<%!
    public void jspInit() {
        // Initialize resources owned by this page instance.
    }
    public void jspDestroy() {
        // Release resources owned by this page instance.
    }
%>
```

For most views, no lifecycle methods are needed. Put shared application resources in appropriately managed Java components.

### 6. JSP elements

**From My Notes.** The pages group JSP syntax into scripting elements, directives, action elements and comments. Each group has a different purpose.

| Group | Syntax | Role |
|---|---|---|
| Scriptlet | `<% ... %>` | Java statements in generated request processing |
| Expression | `<%= ... %>` | Evaluate and write a value |
| Declaration | `<%! ... %>` | Declare servlet class members |
| Directive | `<%@ ... %>` | Supply translation-time instructions |
| Standard action | `<jsp:... />` | Perform a JSP-defined operation |
| JSP comment | `<%-- ... --%>` | Comment removed from response |

#### 6.1 Scriptlet

A scriptlet contains Java statements, such as variable initialization, loops or conditional logic. The statements become part of the generated request-processing method. JSP implicit objects such as `request`, `response`, `out` and, when enabled, `session` are available there.

```jsp
<%
    int a = 10;
    int b = 20;
    out.println(a + b);
%>
```

The example writes `30` to the response. Java statements need normal Java syntax, including semicolons.

**Important.** Scriptlets are supported for legacy pages and teaching. Prefer EL and JSTL for view rendering, and move business logic into Java classes.

#### 6.2 Expression

An expression evaluates one Java expression and writes its result to the page output. The notes show the sum in a heading.

```jsp
<% int a = 10; int b = 20; %>
<h1>Welcome, sum = <%= a + b %></h1>
```

This is conceptually translated into a write such as `out.print(a + b)`. The result is `Welcome, sum = 30`. Do not put a terminating semicolon inside the expression delimiters.

**Additional Explanation.** JSP expressions use Java syntax. EL uses a different syntax, such as `${order.total}`, and normally reads attributes and bean properties.

#### 6.3 Declaration

A declaration adds fields or methods to the generated servlet class, outside `_jspService`. The notes show a count field and an `add` method.

```jsp
<%!
    int count = 0;
    public int add(int a, int b) {
        return a + b;
    }
%>
<h1><%= add(10, 20) %></h1>
```

The heading displays `30`. The field exists on the servlet instance. The implicit request variables are local to the generated service method and are not directly available inside a declared method.

**Technical Correction.** A declaration can contain instance or static members. A mutable count field can be shared by concurrent requests. Do not use it to store per-request data. Use a local variable or request attribute instead.

### 7. Directives

**From My Notes.** Directives instruct the JSP engine how to translate a page. The notes identify `page`, `include` and `taglib`.

#### 7.1 Page directive

The page directive sets page-level options. Common attributes from the notes are shown below.

```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" import="java.util.List" session="true" %>
```

| Attribute | Purpose |
|---|---|
| `language` | Scripting language, normally Java |
| `import` | Makes Java types available in the generated source |
| `contentType` | Sets response media type and optionally character encoding |
| `pageEncoding` | Specifies the page source encoding |
| `session` | Enables or disables participation in an HTTP session |
| `errorPage` | Specifies a JSP error-handling page |
| `isErrorPage` | Marks a JSP as an error page and enables its exception implicit object |

```jsp
<%@ page errorPage="error.jsp" %>
```

In `error.jsp` use `<%@ page isErrorPage="true" %>` and render a general message. The container can also map errors through application configuration.

#### 7.2 Include directive

The include directive inserts another file into the translation unit. The notes show a shared header.

```jsp
<%@ include file="header.jsp" %>
```

Use it for a shared fragment that should be part of the page during translation. The included content is processed with the containing page.

#### 7.3 Taglib directive

The taglib directive declares a tag library prefix and URI. Jakarta Tags 3 uses `jakarta.tags.core` for the core library.

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty username}">
    <h1>Welcome <c:out value="${username}" /></h1>
</c:if>
```

The prefix `c` identifies the library's tags. The URI identifies the tag library; it is not a web page to fetch. The application needs a compatible Jakarta Tags implementation. The condition checks whether the value is present, and `c:out` writes the value.

**Additional Explanation.** Older Java EE examples often use `http://java.sun.com/jsp/jstl/core`. Jakarta Tags 3 introduces the `jakarta.tags.core` URI. Match the examples and libraries to the container generation.

### 8. Standard action elements

**From My Notes.** JSP actions use XML-style syntax and operate as part of request processing. The notes list include, forward, useBean, setProperty, getProperty and param.

#### 8.1 jsp:include

```jsp
<jsp:include page="summary.jsp" />
```

The container invokes the target resource during the request and includes its output in the current response. The target may be a JSP or another suitable resource.

| Include directive | Include action |
|---|---|
| `<%@ include file="header.jsp" %>` | `<jsp:include page="summary.jsp" />` |
| Translation time | Request time |
| Includes source content | Includes generated output |

#### 8.2 jsp:forward

```jsp
<jsp:forward page="welcome.jsp" />
```

The container forwards the request to another resource. The target handles the request. Forward before the response is committed. Request attributes remain available to the target.

#### 8.3 JavaBean actions

```jsp
<jsp:useBean id="student" class="example.Student" scope="request" />
<jsp:setProperty name="student" property="name" value="Asha" />
<p><jsp:getProperty name="student" property="name" /></p>
```

`useBean` looks for the named object in the selected scope and can create it when necessary. `setProperty` calls the corresponding setter. `getProperty` reads the property through its getter and writes the result. A class used this way needs an appropriate public no-argument constructor when the action creates it.

#### 8.4 jsp:param

```jsp
<jsp:include page="summary.jsp">
    <jsp:param name="section" value="orders" />
</jsp:include>
```

`jsp:param` supplies an additional request parameter to an included or forwarded resource. The target can read it using `request.getParameter("section")`. It belongs inside a supported parent action.

### 9. JSP comments

**From My Notes.** JSP comments are ignored by the JSP engine and do not appear in the browser response.

```jsp
<%-- This comment stays on the server. --%>
<!-- This HTML comment may appear in the response source. -->
```

JSP comments use `<%-- --%>`. HTML comments use `<!-- -->` and can be delivered to the browser. Avoid putting private information in response content.

## Part 2 — Practical examples

### 1. Build a small JSP web application

This example combines the concepts into one Maven WAR. It uses Java 25, Jakarta Servlet 6.0, JSP 3.1 and Jakarta Tags 3.0. Deploy it to a recent Tomcat 10.1 installation with Java 25 support. Tomcat supplies the servlet and JSP engines. The WAR includes the tag library implementation.

**Project structure**

```text
jsp-study/
├── pom.xml
└── src/main/
    ├── java/example/
    │   ├── Student.java
    │   └── StudentServlet.java
    └── webapp/
        ├── index.jsp
        ├── basics.jsp
        ├── header.jsp
        ├── summary.jsp
        ├── actions.jsp
        ├── welcome.jsp
        └── WEB-INF/
            └── students.jsp
```

**pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>example</groupId>
  <artifactId>jsp-study</artifactId>
  <version>1.0</version>
  <packaging>war</packaging>
  <properties>
    <maven.compiler.release>25</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>
  <dependencies>
    <dependency>
      <groupId>jakarta.servlet</groupId>
      <artifactId>jakarta.servlet-api</artifactId>
      <version>6.0.0</version>
      <scope>provided</scope>
    </dependency>
    <dependency>
      <groupId>jakarta.servlet.jsp.jstl</groupId>
      <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
      <version>3.0.2</version>
    </dependency>
    <dependency>
      <groupId>org.glassfish.web</groupId>
      <artifactId>jakarta.servlet.jsp.jstl</artifactId>
      <version>3.0.1</version>
    </dependency>
  </dependencies>
  <build>
    <finalName>jsp-study</finalName>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>3.14.1</version>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-war-plugin</artifactId>
        <version>3.4.0</version>
      </plugin>
    </plugins>
  </build>
</project>
```

**Student.java**

```java
package example;

public class Student {
    private String name;

    public Student() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
```

**StudentServlet.java**

```java
package example;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("students", List.of("Asha", "Ravi", "Mira"));
        request.getRequestDispatcher("/WEB-INF/students.jsp")
               .forward(request, response);
    }
}
```

The servlet prepares the data and forwards to the view. The list is available as a request attribute.

**webapp/index.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html><head><title>JSP Study</title></head><body>
  <h1>JSP Study</h1>
  <ul>
    <li><a href="basics.jsp">Scripting examples</a></li>
    <li><a href="actions.jsp">Action examples</a></li>
    <li><a href="students">Student list</a></li>
  </ul>
</body></html>
```

**webapp/header.jsp**

```jsp
<header><h1>JSP Study</h1></header>
```

**webapp/basics.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%! public int add(int a, int b) { return a + b; } %>
<!DOCTYPE html>
<html><head><title>JSP basics</title></head><body>
  <%@ include file="header.jsp" %>
  <% int a = 10; int b = 20; %>
  <p>Scriptlet result
     <% out.print(a + b); %>
  </p>
  <p>Expression result <%= a + b %></p>
  <p>Declaration result <%= add(a, b) %></p>
  <%-- This comment is removed during JSP processing. --%>
</body></html>
```

**webapp/summary.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<p>Summary section loaded.</p>
```

**webapp/actions.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html><head><title>JSP actions</title></head><body>
  <jsp:useBean id="student" class="example.Student" scope="request" />
  <jsp:setProperty name="student" property="name" value="Asha" />
  <p>Student <jsp:getProperty name="student" property="name" /></p>
  <jsp:include page="summary.jsp">
    <jsp:param name="section" value="students" />
  </jsp:include>
  <p><a href="welcome.jsp">Welcome page</a></p>
</body></html>
```

**webapp/welcome.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html><head><title>Welcome</title></head><body>
  <h1>Welcome</h1>
</body></html>
```

To practice forwarding, create **webapp/forward.jsp** with the following single line. Open it directly after deployment.

```jsp
<jsp:forward page="welcome.jsp" />
```

**webapp/WEB-INF/students.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html><head><title>Students</title></head><body>
  <h1>Students</h1>
  <c:if test="${empty students}">
    <p>No students found.</p>
  </c:if>
  <ul>
    <c:forEach var="student" items="${students}">
      <li><c:out value="${student}" /></li>
    </c:forEach>
  </ul>
</body></html>
```

### 2. Run and observe

1. Install JDK 25, Maven and a recent Tomcat 10.1 release. Set JAVA_HOME to the JDK folder and check `java -version` and `mvn -version`.
2. In the folder containing pom.xml, run `mvn package`.
3. Copy `target/jsp-study.war` into the Tomcat `webapps` directory.
4. Start Tomcat using its Windows startup script.
5. Open `http://localhost:8080/jsp-study/`.

The basics page displays three results of 30. The actions page displays Asha and the included summary. The student page displays Asha, Ravi and Mira. The servlet forwards to the JSP under WEB-INF, which is not directly served as a public page.

### 3. Execution sequence

1. Tomcat deploys the WAR and registers the annotated servlet.
2. A request to `/jsp-study/students` invokes `doGet`.
3. The servlet sets the request attribute and forwards to the view.
4. The JSP engine translates and compiles the page if needed.
5. The generated servlet evaluates EL and the JSTL tags.
6. The browser receives the resulting HTML list.

**Real-world use.** A controller can prepare an order summary or account display. The view renders the data. Keep calculations and persistence in Java service classes.

**Troubleshooting.** If tags are unresolved, check that the JSTL dependencies are packaged under WEB-INF/lib. If the server cannot compile Java 25 classes, check the JDK used to start Tomcat. If the page returns 404, check the deployed WAR name and URL path.

## Part 3 — Syntax reference

| Element | Syntax | Use and limitation |
|---|---|---|
| Scriptlet | `<% int n = 3; %>` | Request-method statements |
| Expression | `<%= n %>` | Writes a Java expression |
| Declaration | `<%! int twice(int n) { return n * 2; } %>` | Class members, potentially shared |
| Page | `<%@ page pageEncoding="UTF-8" %>` | Page settings |
| Include directive | `<%@ include file="header.jsp" %>` | Translation-time inclusion |
| Taglib | `<%@ taglib prefix="c" uri="jakarta.tags.core" %>` | Declares a tag library |
| Include action | `<jsp:include page="summary.jsp" />` | Request-time output inclusion |
| Forward | `<jsp:forward page="welcome.jsp" />` | Transfers request processing |
| Use bean | `<jsp:useBean id="student" class="example.Student" />` | Finds or creates a scoped bean |
| Set property | `<jsp:setProperty name="student" property="name" value="Asha" />` | Calls a bean setter |
| Get property | `<jsp:getProperty name="student" property="name" />` | Writes a bean property |
| Parameter | `<jsp:param name="section" value="students" />` | Nested in a supported action |
| JSP comment | `<%-- comment --%>` | Omitted from response |
| EL | `${student.name}` | Reads a property or scoped value |
| JSTL condition | `<c:if test="${not empty students}">...</c:if>` | Conditional view content |

## Part 4 — Revision and interviews

### Quick revision

- JSP produces server-side output through a generated servlet.
- Translation and compilation can be reused across requests.
- `jspInit` initializes an instance, `_jspService` handles requests, and `jspDestroy` releases instance resources.
- Scriptlets run statements, expressions write values, and declarations add members.
- Directives influence translation. Standard actions can perform request-time operations.
- EL and JSTL help keep views focused on presentation.

### Interview questions

**Beginner — What does the browser receive?**  
The generated response, usually HTML. The JSP engine evaluates server-side elements before the response is sent.

**Beginner — Why use JSP with a servlet?**  
A servlet can prepare request data and choose a view. JSP makes the HTML layout easier to read and maintain.

**Intermediate — How is a JSP expression different from a scriptlet?**  
An expression is evaluated and written to the output. A scriptlet contains Java statements and writes output only when its code explicitly does so.

**Intermediate — What is the difference between the two include forms?**  
The directive incorporates source at translation time. The action invokes a resource and includes its output during the request.

**Intermediate — What does the taglib directive do?**  
It associates a prefix with a tag library URI so the JSP engine can interpret tags such as c:if.

**Advanced — Why is a count field in a declaration problematic?**  
The generated servlet instance may handle concurrent requests. Unsynchronized changes to a shared field can produce inconsistent results.

**Advanced — What happens when a JSP is requested twice?**  
The container generally reuses the compiled servlet if it is current and calls its request service method again. Compilation policy depends on configuration.

**Scenario — A controller passes a list to a JSP. How should the page display it?**  
Set a request attribute in the controller, forward to the view and iterate with `c:forEach`. The practical example demonstrates this flow.

### Common mistakes

- Including a semicolon inside a JSP expression.
- Expecting a declaration method to have direct access to request-local implicit objects.
- Writing response content before attempting a forward.
- Mixing Java EE `javax.servlet` imports with Jakarta Servlet libraries.
- Forgetting the JSTL implementation when using its tags.
- Expecting JSP comments to appear in browser source.

## Part 5 — Coverage checklist

| Source topic | Status |
|---|---|
| JSP definition, HTML example and browser response | Completed |
| Advantages, servlet comparison and MVC | Completed |
| Architecture and translation flow | Completed |
| Compilation reuse and lifecycle | Completed |
| Scriptlets, expressions and declarations | Completed |
| Page directive and attributes | Completed |
| Include and taglib directives, JSTL condition | Completed |
| Include, forward, bean and parameter actions | Completed |
| JSP comments | Completed |
| Some handwritten identifiers at page edges | Unclear in source |

## References

- [Tomcat 10.1 supported specifications](https://tomcat.apache.org/migration-10.1.html)
- [Jakarta Tags 3.0 core reference](https://jakarta.ee/specifications/tags/3.0/tagdocs/c/tld-summary)
