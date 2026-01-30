package com.seamless.security.sample.identity.controller;

import java.util.List;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.sample.identity.model.Student;
import com.seamless.security.sample.identity.repository.StudentRepository;

/**
 * @author William Qin
 **/
@RequestMapping("/student")
@RestController
@AllArgsConstructor
public class StudentController {

	private final StudentRepository studentRepository;

	@PostConstruct
	private void postConstruct() {
		Student[] students = new Student[] { new Student("张三01", 18, "男", "上海", "上海大学"),
				new Student("张三02", 18, "男", "上海", "上海大学"), new Student("张三03", 18, "男", "上海", "复旦大学"),
				new Student("李四", 19, "女", "北京", "北京大学"), new Student("王五", 20, "男", "广州", "广州大学"),
				new Student("赵六", 21, "女", "深圳", "深圳大学"), new Student("孙七", 22, "男", "杭州", "杭州大学"),
				new Student("周八", 23, "女", "厦门", "厦门大学"), new Student("吴九", 24, "男", "苏州", "苏州大学") };
		studentRepository.saveAll(List.of(students));
	}

	@GetMapping("/list")
	public List<Student> list() {
		return studentRepository.findAll();
	}

}
