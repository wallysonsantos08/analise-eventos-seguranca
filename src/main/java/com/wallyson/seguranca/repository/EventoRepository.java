package com.wallyson.seguranca.repository;

import com.wallyson.seguranca.model.EventoSeguranca;
import com.wallyson.seguranca.model.NivelRisco;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso ao banco.
 *
 * Só de estender JpaRepository o Spring já entrega salvar, listar, buscar por id
 * e apagar. Os métodos abaixo são consultas que ele monta a partir do nome:
 * "findByNivelRisco" vira "WHERE nivel_risco = ?".
 */
public interface EventoRepository extends JpaRepository<EventoSeguranca, Long> {

    List<EventoSeguranca> findByNivelRisco(NivelRisco nivelRisco);

    long countByNivelRisco(NivelRisco nivelRisco);
}
