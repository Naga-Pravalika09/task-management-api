package com.example.task_management;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;


class TaskManagementApplicationTests {

	@Test
	void contextLoads() {
	}
	@Test
	void testMainMethod() {

		try (MockedStatic<SpringApplication> mocked =
					 mockStatic(SpringApplication.class)) {

			TaskManagementApplication.main(new String[]{});

			mocked.verify(() ->
					SpringApplication.run(
							TaskManagementApplication.class,
							new String[]{}
					)
			);
		}
	}
}
