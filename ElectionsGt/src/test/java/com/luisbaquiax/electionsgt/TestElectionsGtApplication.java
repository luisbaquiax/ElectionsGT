package com.luisbaquiax.electionsgt;

import org.springframework.boot.SpringApplication;

public class TestElectionsGtApplication {

    public static void main(String[] args) {
        SpringApplication.from(ElectionsGtApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
