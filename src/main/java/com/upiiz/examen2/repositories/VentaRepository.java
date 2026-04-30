package com.upiiz.examen2.repositories;

import com.upiiz.examen2.entities.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v")
    BigDecimal sumTotal();

    @Query("SELECT MONTH(v.fecha), COUNT(v) FROM Venta v WHERE YEAR(v.fecha) = YEAR(CURRENT_DATE) GROUP BY MONTH(v.fecha)")
    List<Object[]> countByMes();

    @Query("SELECT MONTH(v.fecha), SUM(v.total) FROM Venta v WHERE YEAR(v.fecha) = YEAR(CURRENT_DATE) GROUP BY MONTH(v.fecha)")
    List<Object[]> sumByMes();
}
