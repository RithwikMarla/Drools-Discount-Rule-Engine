package com.poc.drools;

import java.util.Arrays;
import java.util.List;

public class RuleEngineDemo {

    public static void main(String[] args) {
        RuleEngineService ruleEngine = new RuleEngineService();

        List<Order> orders = Arrays.asList(
                new Order("ORD-1", 1899.00, "NONE"),
                new Order("ORD-2", 649.00, "SAVE15"),
                new Order("ORD-3", 28999.00, "NONE"),
                new Order("ORD-4", 399.00, "NONE")
        );

        List<Customer> customers = Arrays.asList(
                new Customer("Alice", Customer.Tier.GOLD),
                new Customer("Bob", Customer.Tier.SILVER),
                new Customer("Carol", Customer.Tier.GOLD),
                new Customer("Dave", Customer.Tier.REGULAR)
        );

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            Customer customer = customers.get(i);

            System.out.println("\n=== Evaluating " + order.getId() + " for " + customer + " ===");
            int rulesFired = ruleEngine.evaluate(order, customer);
            System.out.println(rulesFired + " rule(s) fired.");
            System.out.println("Result: " + order);
        }
    }
}
