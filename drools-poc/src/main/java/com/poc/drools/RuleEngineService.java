package com.poc.drools;

import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.internal.io.ResourceFactory;

public class RuleEngineService {

    private final KieContainer kieContainer;

    public RuleEngineService() {
        this.kieContainer = buildContainer();
    }

    private static KieContainer buildContainer() {
        KieServices kieServices = KieServices.Factory.get();

        KieFileSystem kfs = kieServices.newKieFileSystem();
        kfs.write(ResourceFactory.newClassPathResource("rules/DiscountRules.drl"));

        KieBuilder kieBuilder = kieServices.newKieBuilder(kfs);
        kieBuilder.buildAll();

        if (!kieBuilder.getResults().getMessages(Message.Level.ERROR).isEmpty()) {
            throw new IllegalStateException("Rule build failed: " + kieBuilder.getResults().getMessages());
        }

        return kieServices.newKieContainer(kieServices.getRepository().getDefaultReleaseId());
    }

    public int evaluate(Order order, Customer customer) {
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(order);
            kieSession.insert(customer);
            return kieSession.fireAllRules();
        } finally {
            kieSession.dispose();
        }
    }
}
