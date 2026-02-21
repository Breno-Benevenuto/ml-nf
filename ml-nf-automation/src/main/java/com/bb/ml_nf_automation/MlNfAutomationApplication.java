package com.bb.ml_nf_automation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.bb.ml_nf_automation.automation.SebraeNfEmitter;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MlNfAutomationApplication {

	public static void main(String[] args) {
		SpringApplication.run(MlNfAutomationApplication.class, args);
	}

}
