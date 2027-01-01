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
