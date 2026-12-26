package com.example.orders;

import java.util.Arrays;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/** 起動が終わった後に、1 回だけ動く */
@Component
class Demo implements CommandLineRunner {
    private final ApplicationContext context;

    Demo(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) {
        System.out.println("自分のパッケージの Bean:");
        Arrays.stream(context.getBeanDefinitionNames())
                .filter(name -> context.getType(name).getName().startsWith("com.example") || name.equals("clock"))
                .forEach(name -> System.out.println("  " + name));

        OrderService service = context.getBean(OrderService.class);
        OrderImporter importer = context.getBean(OrderImporter.class);
        System.out.println("importer が持つ OrderService は同じもの: " + (importer.orderService == service));
        System.out.println("P001 を 99 個: " + service.register("P001", 99));
    }
}
