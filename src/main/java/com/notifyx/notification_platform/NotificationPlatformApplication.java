package com.notifyx.notification_platform;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableRabbit
public class NotificationPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationPlatformApplication.class, args);
	}

}
