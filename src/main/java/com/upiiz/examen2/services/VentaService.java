package com.upiiz.examen2.services;

import com.upiiz.examen2.entities.Venta;
import com.upiiz.examen2.repositories.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    public List<Venta> listarTodas() {
        return ventaRepository.findAll();
    }

    public Page<Venta> listarPaginado(Pageable pageable) {
        return ventaRepository.findAll(pageable);
    }

    public Venta guardar(Venta venta) {
        return ventaRepository.save(venta);
    }

    public Optional<Venta> buscarPorId(Long id) {
        return ventaRepository.findById(id);
    }

    public void eliminar(Long id) {
        ventaRepository.deleteById(id);
    }

    public long contarTodas() {
        return ventaRepository.count();
    }

    public BigDecimal calcularTotalGeneral() {
        BigDecimal total = ventaRepository.sumTotal();
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<Long> contarVentasPorMes() {
        List<Object[]> raw = ventaRepository.countByMes();
        List<Long> result = new ArrayList<>(java.util.Collections.nCopies(12, 0L));
        for (Object[] row : raw) {
            int mes = ((Number) row[0]).intValue() - 1;
            result.set(mes, ((Number) row[1]).longValue());
        }
        return result;
    }

    public List<BigDecimal> ingresosPorMes() {
        List<Object[]> raw = ventaRepository.sumByMes();
        List<BigDecimal> result = new ArrayList<>(java.util.Collections.nCopies(12, BigDecimal.ZERO));
        for (Object[] row : raw) {
            int mes = ((Number) row[0]).intValue() - 1;
            result.set(mes, row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO);
        }
        return result;
    }
}
