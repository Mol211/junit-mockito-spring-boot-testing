package com.mol211.springboot_test.repository;

import com.mol211.springboot_test.model.Banco;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BancoRepository extends JpaRepository<Banco, Long> {
}
