package com.seamless.security.sample.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.seamless.security.sample.identity.model.Student;

/**
 * @author William Qin
 **/
@Repository
public interface StudentRepository extends JpaRepository<Student, String> {

}
