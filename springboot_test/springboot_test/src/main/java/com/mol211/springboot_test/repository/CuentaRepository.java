package com.mol211.springboot_test.repository;

import com.mol211.springboot_test.model.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    //    List<Cuenta> findAll();
    //    Cuenta findById(Long id);
    //    void update(Cuenta cuenta);
    @Query("select c from Cuenta c where c.persona=?1")
    Optional<Cuenta> findByPersona(String persona);


}
