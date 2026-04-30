package com.upiiz.examen2.repositories;

import com.upiiz.examen2.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p.categoria, COUNT(p) FROM Producto p GROUP BY p.categoria ORDER BY COUNT(p) DESC")
    List<Object[]> countByCategoria();
}
