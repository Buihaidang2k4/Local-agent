package com.localagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class LocalCodingAgentApplication {

	static {
		// Windows ở Việt Nam báo múi giờ "Asia/Saigon", tên cũ mà PostgreSQL 16 từ chối
		if ("Asia/Saigon".equals(TimeZone.getDefault().getID())) {
			TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
		}
	}

	public static void main(String[] args) {
		SpringApplication.run(LocalCodingAgentApplication.class, args);
	}

}
