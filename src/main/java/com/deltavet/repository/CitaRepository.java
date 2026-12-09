package com.deltavet.repository;

import com.deltavet.model.Cita;
import com.deltavet.model.EstadoCita;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    boolean existsByFechaHoraAndEstadoNot(LocalDateTime fechaHora, EstadoCita estadoCita);

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.cliente cl
            JOIN FETCH c.mascota m
            WHERE LOWER(cl.dni) LIKE LOWER(CONCAT('%', :termino, '%'))
               OR LOWER(cl.nombre) LIKE LOWER(CONCAT('%', :termino, '%'))
               OR LOWER(cl.telefono) LIKE LOWER(CONCAT('%', :termino, '%'))
               OR LOWER(m.nombre) LIKE LOWER(CONCAT('%', :termino, '%'))
            ORDER BY c.fechaHora ASC 
                        """)
    List<Cita> buscarPorTermino(@Param("termino")String termino);

    @Query(""" 
            SELECT c FROM Cita c
            JOIN FETCH c.cliente cl
            JOIN FETCH c.mascota m
            WHERE c.fechaHora BETWEEN :inicio AND :fin
            ORDER BY c.fechaHora ASC
            """)
    List<Cita> buscarPorRangoFecha(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin );
}
