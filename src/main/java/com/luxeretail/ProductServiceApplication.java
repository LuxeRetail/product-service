package com.luxeretail;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProductServiceApplication {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--migrate")) {
            com.luxeretail.shared.infrastructure.migration.MigrationCommand.run(args);
            return;
        }
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
