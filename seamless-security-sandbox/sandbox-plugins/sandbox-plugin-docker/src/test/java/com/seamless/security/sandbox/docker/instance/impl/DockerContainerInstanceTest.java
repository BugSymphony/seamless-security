package com.seamless.security.sandbox.docker.instance.impl;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import com.seamless.security.sandbox.core.ExecutionResult;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author William Qin
 **/
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DockerContainerInstanceTest {

	private static final String IMAGE = "alpine:3.20";

	private DockerContainerInstance instance;

	@BeforeAll
	void setup() throws Exception {
		GenericContainer<?> container = new GenericContainer<>(DockerImageName.parse(IMAGE)).withCommand("sleep",
				"300");
		instance = new DockerContainerInstance(container);
		instance.start();

		assertTrue(instance.isRunning(), "Container should be running after start");
	}

	@AfterAll
	void cleanup() throws Exception {
		if (instance != null) {
			instance.stop();
			assertFalse(instance.isRunning(), "Container should be stopped after stop");
		}
	}

	@Test
	void testGetIdAndImage() {
		assertNotNull(instance.getId(), "Container ID should not be null");
		assertEquals(IMAGE, instance.getImage(), "Container image should match");
	}

	@Test
	void testExecuteCommandSuccess() throws Exception {
		ExecutionResult result = instance.execute("echo", "hello");
		assertEquals(0, result.exitCode(), "Exit code should be 0");
		assertEquals("hello\n", result.stdout(), "Stdout should match");
		assertEquals("", result.stderr(), "Stderr should be empty");
	}

	@Test
	void testCopyToAndFromSandbox() throws Exception {
		Path tempFile = Files.createTempFile("testfile", ".txt");
		Files.writeString(tempFile, "test content");

		String containerPath = "/tmp/testfile.txt";
		instance.copyToContainer(tempFile, containerPath);

		Path copyBack = Files.createTempFile("copyback", ".txt");
		instance.copyFromContainer(containerPath, copyBack);

		String content = Files.readString(copyBack);
		assertEquals("test content", content, "File content should be preserved");

		// 清理临时文件
		Files.deleteIfExists(tempFile);
		Files.deleteIfExists(copyBack);
	}

	@Test
	void testExecuteInvalidCommand() throws Exception {
		ExecutionResult result = instance.execute("XXX");
		assertNotEquals(0, result.exitCode(), "Exit code should not be 0");
	}

}